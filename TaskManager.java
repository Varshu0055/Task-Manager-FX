import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.;
import javafx.scene.layout.;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

abstract class AbstractTaskList {
abstract void addTask(String name, int priority);
abstract List getTaskDescriptions();
}

class TaskNode {
String taskName;
int priority;
TaskNode next;
TaskNode prev;

TaskNode(String name, int priority) {
    this.taskName = name;
    this.priority = priority;
}
}

class DoublyTaskList extends AbstractTaskList {
private TaskNode head;

@Override
void addTask(String name, int priority) {
    TaskNode newNode = new TaskNode(name, priority);
    if (head == null) {
        head = newNode;
    } else {
        TaskNode temp = head;
        while (temp.next != null) {
            temp = temp.next;
        }
        temp.next = newNode;
        newNode.prev = temp;
    }
}

@Override
List<String> getTaskDescriptions() {
    List<String> list = new ArrayList<>();
    TaskNode temp = head;
    while (temp != null) {
        list.add("Task: " + temp.taskName + ", Priority: " + temp.priority);
        temp = temp.next;
    }
    return list;
}
}

public class TaskManagerFX extends Application {

private final DoublyTaskList taskList = new DoublyTaskList();
private final ListView<String> taskListView = new ListView<>();
private final Label statusLabel = new Label();

@Override
public void start(Stage primaryStage) {
    // Task Name input
    TextField taskNameInput = new TextField();
    taskNameInput.setPromptText("Task Name");
    taskNameInput.setTooltip(new Tooltip("Enter the name of the task"));

    // Priority input
    TextField priorityInput = new TextField();
    priorityInput.setPromptText("Priority (positive integer)");
    priorityInput.setTooltip(new Tooltip("Enter a positive integer for task priority"));

    // Add Button
    Button addButton = new Button("Add Task");

    // Action for button
    addButton.setOnAction(e -> {
        String taskName = taskNameInput.getText().trim();
        String priorityStr = priorityInput.getText().trim();

        if (taskName.isEmpty() || priorityStr.isEmpty()) {
            statusLabel.setText("⚠ Enter both task name and priority.");
            return;
        }

        try {
            int priority = Integer.parseInt(priorityStr);
            if (priority <= 0) {
                statusLabel.setText("⚠ Priority must be a positive integer.");
                return;
            }

            taskList.addTask(taskName, priority);
            updateTaskListView();
            statusLabel.setText("✅ Task added: " + taskName);

            taskNameInput.clear();
            priorityInput.clear();
        } catch (NumberFormatException ex) {
            statusLabel.setText("❌ Priority must be a valid integer.");
        }
    });

    // Layout setup
    VBox inputBox = new VBox(10,
            new Label("Add New Task"),
            taskNameInput,
            priorityInput,
            addButton
    );
    inputBox.setPadding(new Insets(10));
    inputBox.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5;");

    VBox root = new VBox(15,
            inputBox,
            new Label("Tasks:"),
            taskListView,
            statusLabel
    );
    root.setPadding(new Insets(10));

    taskListView.setPrefHeight(200);

    // Scene and Stage setup
    Scene scene = new Scene(root, 400, 350);
    primaryStage.setTitle("Task Manager - JavaFX");
    primaryStage.setScene(scene);
    primaryStage.show();
}

private void updateTaskListView() {
    taskListView.getItems().setAll(taskList.getTaskDescriptions());
}

public static void main(String[] args) {
    launch(args);
}
}