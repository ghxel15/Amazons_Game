package gui;

import logic.Game;
import model.Move;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HistoryPanel extends JPanel {

    private final DefaultListModel<String> listModel;

    private final JList<String> moveList;

    private final JLabel countLabel;

    public HistoryPanel() {

        setLayout(new BorderLayout(5, 10));

        setPreferredSize(new Dimension(280, 500));

        setBackground(new Color(28, 31, 37));

        setBorder(BorderFactory.createEmptyBorder(
                15, 10, 15, 10
        ));

        JLabel titleLabel =
                new JLabel("Move History");

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        titleLabel.setForeground(Color.WHITE);

        add(titleLabel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();

        moveList = new JList<>(listModel);

        moveList.setBackground(
                new Color(40, 44, 52)
        );

        moveList.setForeground(Color.WHITE);

        moveList.setSelectionBackground(
                new Color(80, 100, 125)
        );

        moveList.setSelectionForeground(
                Color.WHITE
        );

        moveList.setFont(
                new Font("Monospaced", Font.PLAIN, 12)
        );

        moveList.setFixedCellHeight(65);

        moveList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane =
                new JScrollPane(moveList);

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        add(scrollPane, BorderLayout.CENTER);

        countLabel = new JLabel("Total turns: 0");

        countLabel.setForeground(Color.LIGHT_GRAY);

        countLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        add(countLabel, BorderLayout.SOUTH);
    }

    public void updateHistory(Game game) {

        listModel.clear();

        List<Move> moves = game.getMoveHistory();

        for (int i = 0; i < moves.size(); i++) {

            Move move = moves.get(i);

            String text =
                    "<html>" +

                            "<b>Turn " + (i + 1) +

                            " | " + move.getPlayer() +

                            "</b><br>" +

                            move.getFrom() +

                            " &rarr; " +

                            move.getTo() +

                            "<br>Arrow: " +

                            move.getArrow() +

                            "</html>";

            listModel.addElement(text);
        }

        countLabel.setText(
                "Total turns: " + moves.size()
        );

        if (!listModel.isEmpty()) {

            int lastIndex = listModel.size() - 1;

            moveList.setSelectedIndex(lastIndex);

            moveList.ensureIndexIsVisible(lastIndex);
        }
    }
}