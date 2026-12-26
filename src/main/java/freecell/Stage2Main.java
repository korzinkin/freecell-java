package freecell;

import java.util.Scanner;

public class Stage2Main {

    public static void main(String[] args) {
        long seed = args.length == 0
                ? 2026 : Long.parseLong(args[0]);

        Game game = new Game(seed);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            show(game);

            if (game.won()) {
                System.out.println("Victory!");
            } else if (game.stuck()) {
                System.out.println("Dead end!");
            }

            System.out.println(
                    "move FROM TO COUNT | auto | undo | redo | moves | quit"
            );

            if (!scanner.hasNextLine()) {
                return;
            }

            String[] command =
                    scanner.nextLine().trim().split("\\s+");

            try {
                switch (command[0]) {
                    case "move" -> System.out.println(
                            game.play(new Game.Move(
                                    Integer.parseInt(command[1]),
                                    Integer.parseInt(command[2]),
                                    Integer.parseInt(command[3])
                            ))
                    );

                    case "undo" -> System.out.println(game.undo());

                    case "redo" -> System.out.println(game.redo());

                    case "auto" -> System.out.println(game.auto());

                    case "moves" -> game.moves()
                            .forEach(System.out::println);

                    case "quit" -> {
                        return;
                    }

                    default -> System.out.println("Unknown command");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void show(Game game) {
        var state = game.state();

        for (int i = 0; i < state.size(); i++) {
            System.out.print(i + ": ");

            for (int card : state.get(i)) {
                System.out.print(
                        "A23456789TJQK".charAt(Game.rank(card) - 1)
                                + ""
                                + "SHCD".charAt(Game.suit(card))
                                + " "
                );
            }

            System.out.println();
        }
    }
}