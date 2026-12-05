package sudoku.view.strategies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Optional;
import java.util.UUID;

import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import sudoku.dao.factories.SudokuBoardDaoFactory;
import sudoku.dao.interfaces.Dao;
import sudoku.model.models.SudokuBoard;
import sudoku.model.solver.BacktrackingSudokuSolver;

class SaveSudokuBoardToDatabaseStrategyTest {
    private static final String DB_PATH =
            Paths.get("..", "JdbcDao", "sudoku.db").toAbsolutePath().toString();
    private final String gameName = "testGame-" + UUID.randomUUID();
    
    @Test
    void savesBoardUnderPromptedName() throws Exception {
        SaveSudokuBoardStrategy strategy = new SaveSudokuBoardToDatabaseStrategy() {
        //accepts null, which is why it Just Works without editing other files for fx tests/mockito
            @Override
            protected Optional<String> promptForSudokuBoardName(Window ownerWindow) {
                return Optional.of(gameName);
            }
        };
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.setField(0, 0, 5);

        strategy.save(board, null);

        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.createJdbcSudokuBoardDao(DB_PATH)) {
            SudokuBoard saved = dao.read(gameName);
            assertNotNull(saved);
            assertEquals(5, saved.getField(0, 0).getValue());
        }
    }
    
    @AfterEach
    void deleteTestRows() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH)) {
            try (PreparedStatement fields = conn.prepareStatement(
                    "DELETE FROM SUDOKU_FIELDS WHERE board_id IN "
                            + "(SELECT id FROM SUDOKU_BOARDS WHERE name = ?)")) {
                fields.setString(1, gameName);
                fields.executeUpdate();
            }
            try (PreparedStatement boards = conn.prepareStatement(
                    "DELETE FROM SUDOKU_BOARDS WHERE name = ?")) {
                boards.setString(1, gameName);
                boards.executeUpdate();
            }
        }
    }

}