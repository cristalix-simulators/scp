package dev.matswuuu.scp;

public class Main {

    public static void main(String[] args) {
        App app = new App();
        app.init();
        Runtime.getRuntime().addShutdownHook(new Thread(app::destroy));
    }

}
