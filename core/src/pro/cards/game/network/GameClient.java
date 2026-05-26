package pro.cards.game.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import pro.cards.game.screen.ScreenBattle;
import pro.cards.game.screen.ScreenSearch;

public class GameClient {
    private static GameClient instance;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private ScreenSearch searchScreen;
    private ScreenBattle battleScreen;
    private String opponentId;
    private int opponentHero;
    private boolean connected;

    private GameClient() {}

    public static GameClient getInstance() {
        if (instance == null) instance = new GameClient();
        return instance;
    }

    public void connect() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("[CLIENT] Connecting to server...");
                    socket = new Socket("127.0.0.1", 8080);
                    out = new PrintWriter(socket.getOutputStream(), true);
                    in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    connected = true;
                    System.out.println("[CLIENT] Connected to server");

                    if (searchScreen != null && searchScreen.game != null) {
                        int hero = searchScreen.game.selectedCharacter;
                        out.println("SET_HERO:" + hero);
                        System.out.println("[CLIENT] Sent SET_HERO:" + hero);
                    }

                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                String line;
                                while ((line = in.readLine()) != null) {
                                    final String msg = line;
                                    System.out.println("[CLIENT] Received: " + msg);
                                    com.badlogic.gdx.Gdx.app.postRunnable(new Runnable() {
                                        @Override
                                        public void run() {
                                            handleMessage(msg);
                                        }
                                    });
                                }
                            } catch(Exception e) {
                                System.out.println("[CLIENT] Listener error: " + e.getMessage());
                            }
                        }
                    }).start();

                } catch(Exception e) {
                    System.out.println("[CLIENT] Connection error: " + e.getMessage());
                    if (searchScreen != null) {
                        com.badlogic.gdx.Gdx.app.postRunnable(new Runnable() {
                            @Override
                            public void run() {
                                searchScreen.onServerDown();
                            }
                        });
                    }
                }
            }
        }).start();
    }

    private void handleMessage(String msg) {
        System.out.println("[CLIENT] Handling: " + msg);

        if (msg.startsWith("MATCH:") && searchScreen != null) {
            String[] parts = msg.split(":");
            opponentId = parts[1];
            opponentHero = Integer.parseInt(parts[2]);
            System.out.println("[CLIENT] MATCH! Opponent: " + opponentId + ", Hero: " + opponentHero);
            searchScreen.onMatchFound(opponentId, opponentHero);
        }

        if (msg.startsWith("RESULT:") && battleScreen != null) {
            String[] parts = msg.split(":");
            String enemyAction = parts[1];
            String myAction = parts[2];
            System.out.println("[CLIENT] RESULT - My: " + myAction + ", Enemy: " + enemyAction);
            battleScreen.onBattleResult(enemyAction, myAction);
        }

        if (msg.equals("WAIT_OPPONENT") && battleScreen != null) {
            System.out.println("[CLIENT] WAIT_OPPONENT");
            battleScreen.onWaitOpponent();
        }

        if (msg.equals("OPPONENT_DISCONNECTED") && battleScreen != null) {
            System.out.println("[CLIENT] OPPONENT_DISCONNECTED");
            battleScreen.onOpponentDisconnected();
        }
    }

    public void sendHero(int heroIndex) {
        if (out != null) {
            out.println("SET_HERO:" + heroIndex);
            System.out.println("[CLIENT] Sent SET_HERO:" + heroIndex);
        }
    }

    public void sendAction(String action) {
        if (out != null && opponentId != null) {
            out.println("ACTION:" + action);
            System.out.println("[CLIENT] Sent ACTION:" + action);
        } else {
            System.out.println("[CLIENT] Cannot send ACTION - out=" + (out != null) + ", opponentId=" + opponentId);
        }
    }

    public void findMatch() {
        if (out != null) {
            out.println("FIND_MATCH");
            System.out.println("[CLIENT] Sent FIND_MATCH");
        }
    }

    public void cancelSearch() {
        if (out != null) {
            out.println("CANCEL");
            System.out.println("[CLIENT] Sent CANCEL");
        }
    }

    public void endGame() {
        if (out != null) {
            out.println("GAME_END");
            System.out.println("[CLIENT] Sent GAME_END");
        }
        opponentId = null;
    }

    public int getOpponentHero() { return opponentHero; }
    public void setSearchScreen(ScreenSearch s) { searchScreen = s; }
    public void setBattleScreen(ScreenBattle s) { battleScreen = s; }
    public void setOpponentId(String id) { opponentId = id; }

    public void disconnect() {
        try { if(socket != null) socket.close(); } catch(Exception e) {}
    }
}