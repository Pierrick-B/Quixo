import boardifier.control.Logger;
import boardifier.control.StageFactory;
import boardifier.model.Model;
import controller.QuixoController;
import view.QuixoView;
import view.QuixoRootPane;
import javafx.application.Application;
import javafx.stage.Stage;

public class Quixo extends Application {
      public static void main(String[] args) {
        Logger.setLevel(Logger.LOGGER_DEBUG);
        launch(args);
    }
    
    @Override
    public void start(Stage stage) throws Exception {
        Logger.setLevel(Logger.LOGGER_DEBUG);
        
        Model model = new Model();

        StageFactory.registerModelAndView("quixo", "model.QuixoStageModel", "view.QuixoStageView");
        
        QuixoRootPane rootPane = new QuixoRootPane();
        QuixoView view = new QuixoView(model, stage, rootPane);
        QuixoController control = new QuixoController(model, view);
        
        control.setFirstStageName("quixo");
        stage.setTitle("Quixo");
        stage.show();
    }
}
