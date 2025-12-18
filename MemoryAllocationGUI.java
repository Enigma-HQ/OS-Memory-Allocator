package memoryalocation;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.io.PrintStream;

public class MemoryAllocationGUI extends Application {
    
    private MemoryAllocator allocator;
    private VBox memoryDisplay;
    private TextArea logArea;
    private TextField memorySizesField;
    private TextField processesField;
    private ComboBox<String> algorithmChoice;
    private PrintStream originalOut;
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Memory Allocation Simulator");
        
        // Save original System.out
        originalOut = System.out;
        
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));
        mainLayout.setId("main-layout");
        
        // Top: Control Panel
        VBox controlPanel = createControlPanel();
        mainLayout.setTop(controlPanel);
        
        // Center: Memory Visualization
        ScrollPane memoryScroll = createMemoryDisplay();
        mainLayout.setCenter(memoryScroll);
        
        // Bottom: Log Area
        VBox logPanel = createLogPanel();
        mainLayout.setBottom(logPanel);
        
        // Scene
        Scene scene = new Scene(mainLayout, 1100, 750);
        
        // Add CSS (will work if style.css exists, otherwise uses inline styles)
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception e) {
            // CSS file not found, use inline styles
            System.out.println("CSS file not found, using default styling");
        }
        
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Redirect System.out to TextArea
        System.setOut(new PrintStream(new CustomOutputStream(logArea)));
        
        // Initialize with default memory
        initializeMemory(new int[]{50, 150, 100, 200, 100});
    }
    
    private VBox createControlPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(15));
        panel.setId("control-panel");
        panel.getStyleClass().add("panel");
        
        Label title = new Label("🖥️ Memory Allocation Simulator");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.getStyleClass().add("title");
        
        // Memory initialization section
        VBox memorySection = new VBox(8);
        Label memSectionLabel = new Label("Initialize Memory:");
        memSectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        HBox memoryInitBox = new HBox(10);
        memoryInitBox.setAlignment(Pos.CENTER_LEFT);
        Label memLabel = new Label("Memory Blocks (sizes):");
        memLabel.setPrefWidth(150);
        memorySizesField = new TextField("50, 150, 100, 200, 100");
        memorySizesField.setPrefWidth(350);
        memorySizesField.getStyleClass().add("text-field");
        
        Button initButton = new Button("Initialize");
        initButton.getStyleClass().add("init-button");
        initButton.setOnAction(e -> initializeMemoryFromInput());
        
        memoryInitBox.getChildren().addAll(memLabel, memorySizesField, initButton);
        memorySection.getChildren().addAll(memSectionLabel, memoryInitBox);
        
        // Process allocation section
        VBox processSection = new VBox(8);
        Label procSectionLabel = new Label("Allocate Processes:");
        procSectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        HBox processBox = new HBox(10);
        processBox.setAlignment(Pos.CENTER_LEFT);
        Label procLabel = new Label("Processes (sizes):");
        procLabel.setPrefWidth(150);
        processesField = new TextField("10, 100, 120, 20, 40, 140, 180, 80");
        processesField.setPrefWidth(350);
        processesField.getStyleClass().add("text-field");
        
        algorithmChoice = new ComboBox<>();
        algorithmChoice.getItems().addAll("First Fit", "Best Fit", "Worst Fit");
        algorithmChoice.setValue("Best Fit");
        algorithmChoice.getStyleClass().add("combo-box");
        algorithmChoice.setPrefWidth(120);
        
        Button allocateButton = new Button("Allocate");
        allocateButton.getStyleClass().add("allocate-button");
        allocateButton.setOnAction(e -> allocateProcesses());
        
        Button resetButton = new Button("Reset");
        resetButton.getStyleClass().add("reset-button");
        resetButton.setOnAction(e -> resetMemory());
        
        processBox.getChildren().addAll(procLabel, processesField, algorithmChoice, allocateButton, resetButton);
        processSection.getChildren().addAll(procSectionLabel, processBox);
        
        Separator separator = new Separator();
        
        panel.getChildren().addAll(title, separator, memorySection, processSection);
        return panel;
    }
    
    private ScrollPane createMemoryDisplay() {
        memoryDisplay = new VBox(10);
        memoryDisplay.setPadding(new Insets(15));
        memoryDisplay.setAlignment(Pos.TOP_CENTER);
        memoryDisplay.getStyleClass().add("memory-display");
        
        ScrollPane scroll = new ScrollPane(memoryDisplay);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(350);
        scroll.getStyleClass().add("scroll-pane");
        
        return scroll;
    }
    
    private VBox createLogPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));
        panel.getStyleClass().add("log-panel");
        
        Label logLabel = new Label("📋 Allocation Log:");
        logLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(180);
        logArea.getStyleClass().add("log-area");
        
        panel.getChildren().addAll(logLabel, logArea);
        return panel;
    }
    
    private void initializeMemory(int[] sizes) {
        allocator = new MemoryAllocator(sizes);
        updateMemoryDisplay();
        logArea.clear();
        logArea.appendText("✓ Memory initialized with blocks: " + arrayToString(sizes) + "\n");
        logArea.appendText("================================\n");
    }
    
    private void initializeMemoryFromInput() {
        try {
            String[] parts = memorySizesField.getText().split(",");
            int[] sizes = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                sizes[i] = Integer.parseInt(parts[i].trim());
            }
            initializeMemory(sizes);
        } catch (Exception e) {
            showError("Invalid memory sizes. Use format: 50, 150, 100");
        }
    }
    
    private void allocateProcesses() {
        try {
            String[] parts = processesField.getText().split(",");
            int[] processes = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                processes[i] = Integer.parseInt(parts[i].trim());
            }
            
            String algorithm = algorithmChoice.getValue();
            logArea.appendText("\n╔════════════════════════════════╗\n");
            logArea.appendText("║  Starting " + algorithm + " Algorithm  ║\n");
            logArea.appendText("╚════════════════════════════════╝\n");
            
            if (algorithm.equals("First Fit")) {
                allocator.firstFit(processes);
            } else if (algorithm.equals("Best Fit")) {
                allocator.bestFit(processes);
            } else {
                allocator.worthtFit(processes);
            }
            
            updateMemoryDisplay();
            logArea.appendText("\n✓ Allocation complete!\n");
            
        } catch (Exception e) {
            showError("Invalid process sizes. Use format: 10, 100, 120");
        }
    }
    
    private void updateMemoryDisplay() {
        memoryDisplay.getChildren().clear();
        
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(10));
        
        Label header = new Label("Current Memory State");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        header.getStyleClass().add("memory-header");
        
        // Statistics
        int totalSize = 0;
        int freeSize = 0;
        int allocatedSize = 0;
        
        for (Block block : allocator.memory) {
            totalSize += block.size;
            if (block.free) {
                freeSize += block.size;
            } else {
                allocatedSize += block.size;
            }
        }
        
        Label stats = new Label(String.format("Total: %d | Free: %d | Allocated: %d", 
                                              totalSize, freeSize, allocatedSize));
        stats.getStyleClass().add("stats-label");
        
        headerBox.getChildren().addAll(header, new Region(), stats);
        HBox.setHgrow(headerBox.getChildren().get(1), Priority.ALWAYS);
        
        memoryDisplay.getChildren().add(headerBox);
        memoryDisplay.getChildren().add(new Separator());
        
        for (int i = 0; i < allocator.memory.size(); i++) {
            Block block = allocator.memory.get(i);
            HBox blockBox = createBlockVisualization(block, i);
            memoryDisplay.getChildren().add(blockBox);
        }
    }
    
    private HBox createBlockVisualization(Block block, int index) {
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(8));
        box.getStyleClass().add("block-box");
        
        // Block index
        Label indexLabel = new Label(String.format("Block %d", index));
        indexLabel.setPrefWidth(80);
        indexLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        indexLabel.getStyleClass().add("block-index");
        
        // Visual rectangle
        double width = Math.max(block.size * 2.5, 50); // Minimum width of 50
        Rectangle rect = new Rectangle(width, 45);
        
        if (block.free) {
            rect.setFill(Color.rgb(76, 175, 80, 0.7));
            rect.setStroke(Color.rgb(56, 142, 60));
        } else {
            rect.setFill(Color.rgb(244, 67, 54, 0.7));
            rect.setStroke(Color.rgb(198, 40, 40));
        }
        rect.setStrokeWidth(2.5);
        rect.setArcWidth(8);
        rect.setArcHeight(8);
        
        // Add tooltip
        Tooltip tooltip = new Tooltip(String.format("Block %d\nSize: %d\nStatus: %s", 
                                                    index, block.size, 
                                                    block.free ? "FREE" : "ALLOCATED"));
        Tooltip.install(rect, tooltip);
        
        // Size label inside rectangle
        StackPane rectPane = new StackPane(rect);
        Label sizeLabel = new Label(String.valueOf(block.size));
        sizeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        sizeLabel.setTextFill(Color.WHITE);
        rectPane.getChildren().add(sizeLabel);
        
        // Status label
        String status = block.free ? "✓ FREE" : "✗ ALLOCATED";
        Label statusLabel = new Label(status);
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        statusLabel.setPrefWidth(120);
        
        if (block.free) {
            statusLabel.setStyle("-fx-text-fill: #4CAF50;");
        } else {
            statusLabel.setStyle("-fx-text-fill: #f44336;");
        }
        
        box.getChildren().addAll(indexLabel, rectPane, statusLabel);
        return box;
    }
    
    private void resetMemory() {
        initializeMemoryFromInput();
        logArea.appendText("\n🔄 Memory Reset!\n");
        logArea.appendText("================================\n");
    }
    
    private String arrayToString(int[] arr) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i < arr.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @Override
    public void stop() {
        // Restore original System.out
        System.setOut(originalOut);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}