module com.game {
    requires javafx.controls;
    requires javafx.media;
    requires java.sql;
    requires mysql.connector.j;

    exports com.game;
    exports com.game.models;
    exports com.game.fx;
    exports com.game.sound;
    exports com.game.db;
    exports com.game.ui;
}
