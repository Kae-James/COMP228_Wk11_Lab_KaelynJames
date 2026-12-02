// This program is an ATM Banking Simulator
package com.kj.week12;

import com.kj.week12.model.*;
import com.kj.week12.service.AtmService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// Create MainApp class that extends Application
public class MainApp extends Application {

	// Create instance of service class (all ATM work goes through it)
	private final AtmService service = new AtmService();

	// Window, logged-in account, and controls used on both screens
	private Stage stage;
	private Account account;
	private final Label status = new Label(), balanceLabel = new Label();
	private final TextField amountField = new TextField();
	private final ProgressIndicator progress = new ProgressIndicator();
	private final HBox buttons = new HBox(10);
	private final TableView<BankTransaction> table = new TableView<>();

	// Collects results of two ATM threads (StringBuffer is thread-safe, so both threads can add to it)
	private final StringBuffer testResults = new StringBuffer();

	// Set window title, set up history table, and show login screen (start() is called by launch())
	@Override
	public void start(Stage stage) {
		this.stage = stage;
		stage.setTitle("Campus Bank ATM");
		createHistoryTable();
		progress.setPrefSize(20, 20);
		progress.setVisible(false);
		showLogin();
		stage.show();
	}

	// Builds login screen (GridPane with labels in column 0 and fields in column 1)
	private void showLogin() {
		TextField acctField = new TextField();
		PasswordField pinField = new PasswordField();
		Button loginButton = new Button("Login");
		buttons.getChildren().setAll(loginButton, progress);
		status.setText("");

		GridPane form = new GridPane();
		form.setHgap(10);
		form.setVgap(10);
		form.setPadding(new Insets(25));
		form.addRow(0, new Label("Account Number:"), acctField);
		form.addRow(1, new Label("PIN:"), pinField);
		form.add(buttons, 1, 2);
		form.add(status, 0, 3, 2, 1);

		// Login model checks fields (validation at model class), then account is checked in background
		loginButton.setOnAction(event -> {
			Login login;
			try {
				login = new Login(acctField.getText(), pinField.getText());
			} catch (IllegalArgumentException e) {
				status.setText("Error: " + e.getMessage());
				return;
			}
			runTask("Processing...", () -> service.login(login.getAcctNo(), login.getPin()), found -> {
				if (found == null) {
					setBusy(false, "Failed: Invalid account number or PIN.");
				} else {
					account = found;
					showDashboard();
				}
			});
		});
		stage.setScene(new Scene(new VBox(header("Login"), form), 420, 300));
	}

	// Builds dashboard with balance, amount field, buttons, status, and history table
	private void showDashboard() {
		Button depositButton = new Button("Deposit"), withdrawButton = new Button("Withdraw");
		Button refreshButton = new Button("Refresh Balance"), historyButton = new Button("Transaction History");
		Button testButton = new Button("Concurrency Test"), logoutButton = new Button("Logout");
		buttons.getChildren().setAll(depositButton, withdrawButton, refreshButton, historyButton, testButton, logoutButton);

		// Button events (each button runs its method when clicked)
		depositButton.setOnAction(event -> moneyOperation(true));
		withdrawButton.setOnAction(event -> moneyOperation(false));
		refreshButton.setOnAction(event -> refreshBalance());
		historyButton.setOnAction(event -> loadHistory("Successful: History loaded."));
		testButton.setOnAction(event -> concurrencyTest());
		logoutButton.setOnAction(event -> showLogin());

		balanceLabel.setText("$" + account.getBalance());
		VBox content = new VBox(12, new Label("Current Balance:"), balanceLabel,
				new HBox(10, new Label("Amount ($):"), amountField), buttons,
				new HBox(10, progress, status), new Label("Transaction History (newest first):"), table);
		content.setPadding(new Insets(20));

		// Header shows customer name and masked account number
		stage.setScene(new Scene(new VBox(header("Welcome, " + account.getCustomerName() + "  |  Account " + account.getMaskedNumber()), content), 900, 600));
		loadHistory("Successful: Logged in.");
	}

	// Creates history table columns
	private void createHistoryTable() {
		DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		table.getColumns().add(column("ID", BankTransaction::getTransactionId));
		table.getColumns().add(column("Date / Time", t -> t.getTransactionTime().format(format)));
		table.getColumns().add(column("Type", BankTransaction::getTransactionType));
		table.getColumns().add(column("Amount", t -> "$" + t.getAmount()));
		table.getColumns().add(column("Balance After", t -> "$" + t.getBalanceAfter()));
		table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	// Makes one table column (value says which BankTransaction value to show)
	private TableColumn<BankTransaction, Object> column(String heading, Function<BankTransaction, Object> value) {
		TableColumn<BankTransaction, Object> col = new TableColumn<>(heading);
		col.setCellValueFactory(data -> new SimpleObjectProperty<>(value.apply(data.getValue())));
		return col;
	}

	// Deposit (isDeposit is true) or withdraw (isDeposit is false), then reload history
	private void moneyOperation(boolean isDeposit) {
		BigDecimal amount = readAmount();
		if (amount == null) return;
		String action = isDeposit ? "Deposit" : "Withdrawal";
		runTask("Processing " + action.toLowerCase() + " of $" + amount + "...",
				() -> isDeposit ? service.deposit(account.getAccountId(), amount) : service.withdraw(account.getAccountId(), amount),
				updated -> {
					account = updated;
					balanceLabel.setText("$" + account.getBalance());
					amountField.clear();
					loadHistory("Successful: " + action + " of $" + amount + ". New balance $" + account.getBalance());
				});
	}

	// Refresh balance (reads account again)
	private void refreshBalance() {
		runTask("Processing: refreshing balance...", () -> service.getAccount(account.getAccountId()), updated -> {
			account = updated;
			balanceLabel.setText("$" + account.getBalance());
			setBusy(false, "Successful: Balance refreshed.");
		});
	}

	// Transaction history (loads rows, fills table, then shows doneMessage)
	private void loadHistory(String doneMessage) {
		runTask("Processing: loading transaction history...", () -> service.getRecentTransactions(account.getAccountId()), rows -> {
			table.getItems().setAll(rows);
			setBusy(false, doneMessage);
		});
	}

	// Concurrency test (ATM-1 and ATM-2 withdraw same amount from same account at same time)
	// Enter amount more than half of balance, so both together are more than balance
	private void concurrencyTest() {
		BigDecimal amount = readAmount();
		if (amount == null) return;
		testResults.setLength(0);
		runTask("Processing: ATM-1 and ATM-2 are both withdrawing $" + amount + "...", () -> {
			testResults.append("Starting balance: $" + service.getAccount(account.getAccountId()).getBalance() + "\n");
			// Start both ATM threads together, then join() waits until both are finished
			Thread atm1 = new Thread(() -> testWithdraw(amount), "ATM-1"), atm2 = new Thread(() -> testWithdraw(amount), "ATM-2");
			atm1.start();
			atm2.start();
			atm1.join();
			atm2.join();
			return service.getAccount(account.getAccountId());
		}, updated -> {
			account = updated;
			balanceLabel.setText("$" + account.getBalance());
			testResults.append("Final balance: $" + account.getBalance());
			// Show results in popup
			Alert alert = new Alert(Alert.AlertType.INFORMATION, testResults.toString());
			alert.setHeaderText("Concurrency Test Results");
			alert.getDialogPane().setPrefWidth(480);
			alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
			alert.show();
			loadHistory("Successful: Concurrency test finished.");
		});
	}

	// Runs inside ATM-1 or ATM-2 (tries one withdrawal and records result)
	private void testWithdraw(BigDecimal amount) {
		String atm = Thread.currentThread().getName();
		testResults.append(atm + " requests $" + amount + "\n");
		try {
			testResults.append(atm + ": Successful - balance now $" + service.withdraw(account.getAccountId(), amount).getBalance() + "\n");
		} catch (Exception e) {
			testResults.append(atm + ": Failed - " + e.getMessage() + "\n");
		}
	}

	// Reads amount field (returns null and shows error if it is not number)
	private BigDecimal readAmount() {
		try {
			return new BigDecimal(amountField.getText().trim());
		} catch (NumberFormatException e) {
			status.setText("Error: Enter an amount as a number (e.g. 50.00).");
			return null;
		}
	}

	// Runs work on background thread with JavaFX Task, so window never freezes
	// setOnSucceeded and setOnFailed run back on JavaFX Application Thread, so they can change screen
	private <T> void runTask(String message, Callable<T> work, Consumer<T> done) {
		setBusy(true, message);
		Task<T> task = new Task<>() {
			@Override
			protected T call() throws Exception { return work.call(); }
		};
		task.setOnSucceeded(e -> done.accept(task.getValue()));
		task.setOnFailed(e -> setBusy(false, error(task.getException())));
		Thread thread = new Thread(task);
		// Daemon thread stops when window closes
		thread.setDaemon(true);
		thread.start();
	}

	// While busy, disable buttons (so nothing is submitted twice), show progress and status
	private void setBusy(boolean busy, String message) {
		buttons.setDisable(busy);
		progress.setVisible(busy);
		status.setText(message);
	}

	// Turns database error into message
	private String error(Throwable t) {
		return t instanceof SQLException ? "Failed: Could not reach the database. Is MySQL running?" : "Failed: " + t.getMessage();
	}

	// Creates title and header at top of both screens
	private Label header(String text) {
		Label header = new Label("Campus Bank ATM  -  " + text);
		header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-color: #B880C0;");
		header.setPadding(new Insets(15));
		header.setMaxWidth(Double.MAX_VALUE);
		return header;
	}

	// Starts everything
	public static void main(String[] args) {
		launch(args);
	}
}