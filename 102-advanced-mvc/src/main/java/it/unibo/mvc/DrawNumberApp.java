package it.unibo.mvc;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 */
public final class DrawNumberApp implements DrawNumberViewObserver {
    private static final String SEP = File.separator;
    private static int MIN;
    private static int MAX;
    private static int ATTEMPTS;

    private final DrawNumber model;
    private final List<DrawNumberView> views;

    /**
     * @param views
     *            the views to attach
     */
    public DrawNumberApp(final DrawNumberView... views) {
        /*
         * Side-effect proof
         */
        this.views = Arrays.asList(Arrays.copyOf(views, views.length));
        for (final DrawNumberView view: views) {
            view.setObserver(this);
            view.start();
        }
        startReading();
        this.model = new DrawNumberImpl(MIN, MAX, ATTEMPTS);
    }

    public void startReading() {
        try {
            FileInfoReader fr = new FileInfoReader("config.yml");
            Map<String, Integer> data = fr.read();
            MIN = data.get("minimum");
            MAX = data.get("maximum");
            ATTEMPTS = data.get("attempts");
        } catch (final IOException e) {
            System.out.println("error during extraction from file, message: "+ e.getMessage());
            MIN = 0;
            MAX = 100;
            ATTEMPTS = 10;
        }
    }

    @Override
    public void newAttempt(final int n) {
        try {
            final DrawResult result = model.attempt(n);
            for (final DrawNumberView view: views) {
                view.result(result);
            }
        } catch (IllegalArgumentException e) {
            for (final DrawNumberView view: views) {
                view.numberIncorrect();
            }
        }
    }

    @Override
    public void resetGame() {
        this.model.reset();
    }

    @Override
    public void quit() {
        /*
         * A bit harsh. A good application should configure the graphics to exit by
         * natural termination when closing is hit. To do things more cleanly, attention
         * should be paid to alive threads, as the application would continue to persist
         * until the last thread terminates.
         */
        System.exit(0);
    }

    /**
     * @param args
     *            ignored
     * @throws FileNotFoundException
     */
    public static void main(final String... args) throws FileNotFoundException {
        DrawNumberViewImpl gui1 = new DrawNumberViewImpl();
        DrawNumberViewImpl gui2 = new DrawNumberViewImpl();
        PrintStreamView cli1 = new PrintStreamView(System.out);
        PrintStream inpstr = new PrintStream(new File(System.getProperty("user.home") + SEP + "logger.txt"));
        PrintStreamView log1 = new PrintStreamView(inpstr);
        new DrawNumberApp(gui1, gui2, cli1, log1);
    }
}
