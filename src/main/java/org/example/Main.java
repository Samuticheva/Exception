package org.example;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;

import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        DefaultTerminalFactory factory = new DefaultTerminalFactory();
        factory.setInitialTerminalSize(new TerminalSize(60, 20));
        factory.setTerminalEmulatorFontConfiguration(
                SwingTerminalFontConfiguration.getDefaultOfSize(24)
        );

        try (Terminal terminal = factory.createSwingTerminal()) {
            if (terminal instanceof com.googlecode.lanterna.terminal.swing.SwingTerminalFrame frame) {
                frame.setVisible(true);
                frame.toFront();
            }
            Screen screen = new TerminalScreen(terminal);
            screen.startScreen();

            // Оконный менеджер (GUI)
            final WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen, new DefaultWindowManager(), new EmptySpace(TextColor.ANSI.BLUE));

            // Компоненты интерфейса
            final FileManager fileManager = new FileManager();
            final String filename = "DerZettel.txt";

            Panel mainPanel = new Panel();
            mainPanel.setLayoutManager(new GridLayout(1));

            mainPanel.addComponent(new Label("Выберите действие:"));
            mainPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

            mainPanel.addComponent(new Button("1. Записать в файл", () -> {
                try {
                    handleWriteOperation(textGUI, fileManager, filename);
                } catch (ExceptionFileOperation e) {
                    handleError(textGUI, e);
                }
            }));

            mainPanel.addComponent(new Button("2. Прочитать из файла", () -> {
                try {
                    handleReadOperation(textGUI, fileManager, filename);
                } catch (ExceptionFileOperation e) {
                    handleError(textGUI, e);
                }
            }));

            mainPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

            final BasicWindow window = new BasicWindow("«Запишу и прочитаю»");
            window.setComponent(mainPanel);

            mainPanel.addComponent(new Button("0. Выйти", window::close));

            // Запуск GUI
            textGUI.addWindowAndWait(window);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private static void handleWriteOperation(WindowBasedTextGUI textGUI, FileManager fileManager, String filename) throws ExceptionFileOperation {
        Panel panel = new Panel(new GridLayout(1));
        final TextBox textBox = new TextBox(new TerminalSize(50, 5));
        panel.addComponent(new Label("Введите текст и нажмите 'OK'"));
        panel.addComponent(textBox);
        BasicWindow inputWindow = new BasicWindow("Запись в файл");
        inputWindow.setComponent(panel);
        Panel buttonPanel = new Panel(new GridLayout(2));
        boolean[] result = {false};
        buttonPanel.addComponent(new Button("OK", () -> {
            result[0] = true;
            inputWindow.close();
        }));
        buttonPanel.addComponent(new Button("Отмена", inputWindow::close));
        panel.addComponent(buttonPanel);
        textGUI.addWindowAndWait(inputWindow);
        if (result[0]) {
            String dataToWrite = textBox.getText();
            if (dataToWrite != null && !dataToWrite.isEmpty()) {
                fileManager.writeDataToFile(filename, dataToWrite);
                MessageDialog.showMessageDialog(textGUI, "Успех! ✓", "Данные успешно записаны в файл " + filename, MessageDialogButton.OK);
            }
        }
    }

    private static void handleReadOperation(WindowBasedTextGUI textGUI, FileManager fileManager, String filename) throws ExceptionFileOperation {
        String readData = fileManager.readDataFromFile(filename);
        MessageDialog.showMessageDialog(textGUI, "Содержимое файла '" + filename + "'", readData, MessageDialogButton.OK);
    }

    private static void handleError(WindowBasedTextGUI textGUI, ExceptionFileOperation e) {
        String errorMessage = "Сообщение: " + e.getMessage() + "\nПричина: " + (e.getCause() != null ? e.getCause().getMessage() : "неизвестна");
        MessageDialog.showMessageDialog(textGUI, "Окак... Произошла ошибочка!", errorMessage, MessageDialogButton.OK);
    }
}