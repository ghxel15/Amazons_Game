package logic;

import model.Board;
import model.Position;

public interface RayValidator {

    boolean isValid(Board board,
                    Position from,
                    Position to);
}