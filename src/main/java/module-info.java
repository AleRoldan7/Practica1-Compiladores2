module com.compi2.practica1compiladores2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires org.antlr.antlr4.runtime;
    requires static lombok;
    requires org.fxmisc.richtext;
    requires jdk.jfr;
    requires java.desktop;

    opens com.compi2.practica1compiladores2 to javafx.fxml;
    exports com.compi2.practica1compiladores2;
    exports ui.view;
    exports ui.button_option;
}