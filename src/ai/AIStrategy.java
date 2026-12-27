package ai;

import model.Board;
import model.Move;
import model.Player;

public interface AIStrategy {

    Move chooseMove(Board board, Player player);

    String getName();
}