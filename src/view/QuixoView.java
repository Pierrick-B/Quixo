package view;

import boardifier.model.Model;
import boardifier.view.RootPane;
import boardifier.view.View;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

public class QuixoView extends View {
    private MenuItem menuNewGame;
    private MenuItem menuIntro;
    private MenuItem menuQuit;

    public QuixoView(Model model, Stage stage, RootPane rootPane) {
        super(model, stage, rootPane);
    }    @Override
    protected void createMenuBar() {
        menuBar = new MenuBar();
        Menu menu1 = new Menu("Game");
        menuNewGame = new MenuItem("New Game");
        menuIntro = new MenuItem("Back to Menu");
        menuQuit = new MenuItem("Quit");
        menu1.getItems().add(menuNewGame);
        menu1.getItems().add(menuIntro);
        menu1.getItems().add(menuQuit);
        menuBar.getMenus().add(menu1);
    }    public MenuItem getMenuNewGame() {
        return menuNewGame;
    }

    public MenuItem getMenuIntro() {
        return menuIntro;
    }

    public MenuItem getMenuQuit() {
        return menuQuit;
    }
    

}
