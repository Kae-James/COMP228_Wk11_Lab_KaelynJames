// This program lists which libraries are used (javafx.controls for screens, java.sql for JDBC)
module COMP228_Wk11_Lab_KaelynJames {
	requires javafx.controls;
	requires java.sql;

	// Let JavaFX start MainApp
	opens com.kj.week12 to javafx.graphics;
}
