package tryciti;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class App extends Application {

    // Stock symbol for the Dow Jones Industrial Average
    private static final String SYMBOL = "^DJI";
    // Wait time in seconds between queries
    private static final int FETCH_INTERVAL_SECONDS = 5;
    
    // Queue for containing timestamps and stock price
    private Queue<ArrayList<Object>> stockDataQueue = new LinkedList<>();
    
    // Use mock price generator to avoid API rate limiting
    private MockPriceGenerator priceGenerator = new MockPriceGenerator();
    
    // JavaFX chart components
    private XYChart.Series<Number, Number> series;
    private int tickCounter = 0;
    
    // Executor for scheduled price fetching
    private ScheduledExecutorService scheduler;
    
    // Date formatter for console output
    private SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");

    @Override
    public void start(Stage stage) {
        stage.setTitle("DJIA Stock Price Tracker");
        
        // Create the x-axis (time ticks)
        final NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Time Tick");
        xAxis.setAutoRanging(true);
        
        // Create the y-axis (stock price)
        final NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Stock Price ($)");
        yAxis.setAutoRanging(true);
        
        // Create the line chart
        final LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("DJIA Stock Price Over Time");
        lineChart.setCreateSymbols(true);
        lineChart.setLegendVisible(true);
        
        // Create data series
        series = new XYChart.Series<>();
        series.setName(SYMBOL);
        lineChart.getData().add(series);
        
        // Create scene and add to stage
        Scene scene = new Scene(lineChart, 800, 600);
        stage.setScene(scene);
        stage.show();
        
        // Print startup message to console
        System.out.println("DJIA Stock Price Tracker (Mock Mode)");
        System.out.println("Generating simulated prices for: " + SYMBOL);
        System.out.println("========================================\n");
        
        // Start the scheduled task to fetch prices
        startPriceFetching();
    }
    
    /**
     * Starts the scheduled task to fetch stock prices every 5 seconds
     */
    private void startPriceFetching() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        
        scheduler.scheduleAtFixedRate(() -> {
            // Generate mock price data
            BigDecimal price = priceGenerator.getNextPrice();
            // Record the timestamp for the query
            Date timestamp = new Date();
            
            // Add the stockData to the queue, in the form (timestamp, price)
            ArrayList<Object> stockData = new ArrayList<>();
            stockData.add(timestamp);
            stockData.add(price);
            stockDataQueue.add(stockData);
            
            // Print the stockData to console
            System.out.println(stockData);
            
            // Update the chart on the JavaFX Application Thread
            final int currentTick = tickCounter++;
            final double priceValue = price.doubleValue();
            
            Platform.runLater(() -> {
                // Add new data point to the chart
                series.getData().add(new XYChart.Data<>(currentTick, priceValue));
            });
            
        }, 0, FETCH_INTERVAL_SECONDS, TimeUnit.SECONDS);
    }
    
    @Override
    public void stop() {
        // Shutdown the scheduler when application closes
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(3, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
        }
        System.out.println("\nApplication stopped. Total data points: " + stockDataQueue.size());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
