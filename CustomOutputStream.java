package memoryalocation;

import javafx.scene.control.TextArea;

public class CustomOutputStream extends java.io.OutputStream {
    private TextArea textArea;
    
    public CustomOutputStream(TextArea textArea) {
        this.textArea = textArea;
    }
    
    @Override
    public void write(int b) {
        javafx.application.Platform.runLater(() -> 
            textArea.appendText(String.valueOf((char) b))
        );
    }
}
