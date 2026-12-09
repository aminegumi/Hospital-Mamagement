package org.clinique.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;
import javafx.concurrent.Task;
import org.clinique.ai.EngineeringAssistant;

public class AiAssistantController {
    @FXML private TextArea chatArea;
    @FXML private Button integrityButton;
    @FXML private Button reliabilityButton;
    private final EngineeringAssistant assistant = EngineeringAssistant.fromEnvironment();

    @FXML private void explainIntegrity() { explain(EngineeringAssistant.Scenario.DATA_INTEGRITY); }
    @FXML private void explainReliability() { explain(EngineeringAssistant.Scenario.API_RELIABILITY); }

    private void explain(EngineeringAssistant.Scenario scenario) {
        integrityButton.setDisable(true);
        reliabilityButton.setDisable(true);
        Task<EngineeringAssistant.Result> task = new Task<>() {
            @Override protected EngineeringAssistant.Result call() { return assistant.explain(scenario); }
        };
        task.setOnSucceeded(event -> {
            var result = task.getValue();
            chatArea.setText(result.source() + "\n\n" + result.explanation());
            enable();
        });
        task.setOnFailed(event -> {
            chatArea.setText("Demonstration unavailable.");
            enable();
        });
        Thread thread = new Thread(task, "synthetic-assistant");
        thread.setDaemon(true);
        thread.start();
    }

    private void enable() {
        integrityButton.setDisable(false);
        reliabilityButton.setDisable(false);
    }
}
