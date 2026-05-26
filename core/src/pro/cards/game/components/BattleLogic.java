package pro.cards.game.components;

import com.badlogic.gdx.Gdx;
import pro.cards.game.MyGdxGame;
import pro.cards.game.network.GameClient;

public class BattleLogic {
    private MyGdxGame myGdxGame;
    private GameClient gameClient;

    public int playerHealth;
    public int enemyHealth;
    public int maxHealth = 100;

    public boolean isBot;
    public String opponentId;

    public boolean battleActive;
    public boolean gameEnded;
    public boolean waitingForOpponent;

    public int playerDefendCount;
    public int enemyDefendCount;
    public int playerAttackCount;
    public int enemyAttackCount;
    public int playerHealCount;
    public int enemyHealCount;

    public float afkTimer;

    public String battleMessage;
    public float messageTimer;

    public BattleLogic(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        this.gameClient = GameClient.getInstance();
    }

    public void resetBattle() {
        playerHealth = maxHealth;
        enemyHealth = maxHealth;
        battleActive = true;
        gameEnded = false;
        waitingForOpponent = false;

        playerDefendCount = 0;
        enemyDefendCount = 0;
        playerAttackCount = 0;
        enemyAttackCount = 0;
        playerHealCount = 0;
        enemyHealCount = 0;

        afkTimer = 0;

        battleMessage = "";
        messageTimer = 0;
    }

    public void onWaitOpponent() {
        waitingForOpponent = true;
        afkTimer = 0;
        battleMessage = "WAITING FOR OPPONENT...";
        messageTimer = 3;
    }

    public void onOpponentDisconnected() {
        battleActive = false;
        gameEnded = true;
        battleMessage = "OPPONENT DISCONNECTED!";
        messageTimer = 3;

        new Thread(new Runnable() {
            @Override
            public void run() {
                try { Thread.sleep(3000); } catch (Exception e) {}
                Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        myGdxGame.setScreen(myGdxGame.screenMenu);
                    }
                });
            }
        }).start();
    }

    public void autoAction() {
        if (!battleActive || gameEnded || waitingForOpponent) return;

        if (isBot) {
            int randomAction;

            if (playerHealth < 30) {
                randomAction = (int)(Math.random() * 2);
                randomAction = (randomAction == 0) ? 0 : 2;
            } else if (enemyHealth < 30) {
                randomAction = (int)(Math.random() * 2);
            } else {
                randomAction = (int)(Math.random() * 3);
            }

            String action = randomAction == 0 ? "ATTACK" : (randomAction == 1 ? "DEFEND" : "HEAL");
            performAction(action);
        } else {
            performAction("ATTACK");
            battleMessage = "AUTO ATTACK!";
            messageTimer = 2;
        }
    }

    public void performAction(String action) {
        waitingForOpponent = true;
        afkTimer = 0;
        gameClient.sendAction(action);
        battleMessage = "YOU USED " + action + "!";
        messageTimer = 1;
    }

    public void onBattleResult(String enemyActionStr, String myActionStr) {
        waitingForOpponent = false;

        int myAction = -1;
        int enemyAction = -1;

        if (myActionStr.equals("ATTACK")) myAction = 0;
        else if (myActionStr.equals("DEFEND")) myAction = 1;
        else if (myActionStr.equals("HEAL")) myAction = 2;

        if (enemyActionStr.equals("ATTACK")) enemyAction = 0;
        else if (enemyActionStr.equals("DEFEND")) enemyAction = 1;
        else if (enemyActionStr.equals("HEAL")) enemyAction = 2;

        // Обновление счетчиков повторных действий
        playerAttackCount = (myAction == 0) ? playerAttackCount + 1 : 0;
        playerDefendCount = (myAction == 1) ? playerDefendCount + 1 : 0;
        playerHealCount = (myAction == 2) ? playerHealCount + 1 : 0;
        enemyAttackCount = (enemyAction == 0) ? enemyAttackCount + 1 : 0;
        enemyDefendCount = (enemyAction == 1) ? enemyDefendCount + 1 : 0;
        enemyHealCount = (enemyAction == 2) ? enemyHealCount + 1 : 0;

        int damageToEnemy = 0;
        int damageToPlayer = 0;
        int healToPlayer = 0;
        int healToEnemy = 0;

        boolean playerHealInterrupted = false;
        boolean enemyHealInterrupted = false;

        // === Обработка действия ИГРОКА ===
        switch (myAction) {
            case 0: // ИГРОК АТАКУЕТ
                switch (enemyAction) {
                    case 0: // Враг атакует
                        damageToEnemy = calculateAttackDamage(playerAttackCount);
                        damageToPlayer = calculateAttackDamage(enemyAttackCount);
                        battleMessage = "TRADE! -" + damageToEnemy + " / -" + damageToPlayer;
                        break;
                    case 1: // Враг защищается
                        damageToEnemy = calculateAttackVsDefend(playerAttackCount, enemyDefendCount);
                        damageToPlayer = calculateReflectDamage(damageToEnemy, enemyDefendCount);
                        battleMessage = "ATTACK BLOCKED! -" + damageToEnemy + " | REFLECT -" + damageToPlayer;
                        break;
                    case 2: // Враг лечится
                        damageToEnemy = calculateCriticalDamage(playerAttackCount);
                        enemyHealInterrupted = true; // Лечение прервано атакой
                        battleMessage = "CRITICAL HIT! -" + damageToEnemy + " (HEAL INTERRUPTED)";
                        break;
                }
                break;

            case 1: // ИГРОК ЗАЩИЩАЕТСЯ
                switch (enemyAction) {
                    case 0: // Враг атакует
                        damageToPlayer = calculateAttackVsDefend(enemyAttackCount, playerDefendCount);
                        damageToEnemy = calculateReflectDamage(damageToPlayer, playerDefendCount);
                        battleMessage = "DEFENDED! TAKEN -" + damageToPlayer + " | REFLECT -" + damageToEnemy;
                        break;
                    case 1: // Враг защищается
                        battleMessage = "BOTH DEFEND!";
                        break;
                    case 2: // Враг лечится
                        healToEnemy = calculateHeal(enemyHealCount);
                        battleMessage = "ENEMY HEALS +" + healToEnemy;
                        break;
                }
                break;

            case 2: // ИГРОК ЛЕЧИТСЯ
                switch (enemyAction) {
                    case 0: // Враг атакует
                        damageToPlayer = calculateCriticalDamage(enemyAttackCount);
                        playerHealInterrupted = true; // Лечение прервано атакой
                        damageToEnemy = calculateReflectDamage(damageToPlayer, playerDefendCount);
                        battleMessage = "HEAL INTERRUPTED! TAKE CRITICAL -" + damageToPlayer + " | REFLECT -" + damageToEnemy;
                        break;
                    case 1: // Враг защищается
                        healToPlayer = calculateHeal(playerHealCount);
                        battleMessage = "HEAL +" + healToPlayer;
                        break;
                    case 2: // Враг лечится
                        healToPlayer = calculateHeal(playerHealCount);
                        healToEnemy = calculateHeal(enemyHealCount);
                        battleMessage = "BOTH HEAL! +" + healToPlayer + " / +" + healToEnemy;
                        break;
                }
                break;
        }

        // Применяем урон
        if (damageToEnemy > 0) {
            enemyHealth -= damageToEnemy;
        }

        if (damageToPlayer > 0) {
            playerHealth -= damageToPlayer;
        }

        // Применяем лечение (ТОЛЬКО если не прервано атакой)
        if (healToPlayer > 0 && !playerHealInterrupted) {
            playerHealth = Math.min(maxHealth, playerHealth + healToPlayer);
        } else if (playerHealInterrupted && myAction == 2) {
            battleMessage += " | HEAL FAILED!";
        }

        if (healToEnemy > 0 && !enemyHealInterrupted) {
            enemyHealth = Math.min(maxHealth, enemyHealth + healToEnemy);
        } else if (enemyHealInterrupted && enemyAction == 2) {
            battleMessage += " | ENEMY HEAL FAILED!";
        }

        playerHealth = Math.max(0, playerHealth);
        enemyHealth = Math.max(0, enemyHealth);

        messageTimer = 2;
        checkGameOver();
    }

    // Расчет обычного урона с ослаблением при повторных атаках
    private int calculateAttackDamage(int attackCount) {
        int baseDamage = 20;
        float weakness = Math.min(0.5f, attackCount * 0.15f); // -15% за каждую повторную атаку
        int damage = (int)(baseDamage * (1.0f - weakness));
        return Math.max(5, damage);
    }

    // Расчет урона атаки против защиты (уменьшенный)
    private int calculateAttackVsDefend(int attackCount, int defendCount) {
        int baseDamage = 20;
        float attackWeakness = Math.min(0.5f, attackCount * 0.15f);
        float defendBonus = Math.min(0.5f, defendCount * 0.1f);
        float reduction = 0.5f + defendBonus; // Базовая защита 50%
        reduction = Math.min(0.8f, reduction);
        reduction *= (1.0f - attackWeakness);
        int damage = (int)(baseDamage * (1.0f - reduction));
        return Math.max(2, damage);
    }

    // Расчет отраженного урона (чуть больше получаемого)
    private int calculateReflectDamage(int takenDamage, int defendCount) {
        float reflectBonus = Math.min(0.3f, defendCount * 0.05f); // +5% за повторную защиту
        float reflectMultiplier = 0.6f + reflectBonus; // 60% отражения + бонус
        int reflectDamage = (int)(takenDamage * reflectMultiplier);
        return Math.max(1, reflectDamage);
    }

    // Расчет критического урона (атака против лечения)
    private int calculateCriticalDamage(int attackCount) {
        int baseDamage = 35; // Базовый крит урон
        float attackWeakness = Math.min(0.5f, attackCount * 0.15f);
        int damage = (int)(baseDamage * (1.0f - attackWeakness));
        return Math.max(10, damage);
    }

    // Расчет лечения с ослаблением при повторном лечении
    private int calculateHeal(int healCount) {
        int baseHeal = 25;
        float weakness = Math.min(0.5f, healCount * 0.15f); // -15% за повторное лечение
        int heal = (int)(baseHeal * (1.0f - weakness));
        return Math.max(10, heal);
    }

    private void checkGameOver() {
        if ((playerHealth <= 0 || enemyHealth <= 0) && !gameEnded) {
            gameEnded = true;
            battleActive = false;
            boolean playerWon = enemyHealth <= 0;
            battleMessage = playerWon ? "VICTORY!" : "DEFEAT...";
            messageTimer = 3;
            gameClient.endGame();

            new Thread(new Runnable() {
                @Override
                public void run() {
                    try { Thread.sleep(3000); } catch (Exception e) {}
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            myGdxGame.setScreen(myGdxGame.screenMenu);
                        }
                    });
                }
            }).start();
        }
    }

    public void update(float delta) {
        if (!battleActive || gameEnded) return;

        if (!isBot && !gameEnded && !waitingForOpponent) {
            afkTimer += delta;
            if (afkTimer >= 15) autoAction();
        }

        if (isBot && !waitingForOpponent && battleActive && !gameEnded) {
            afkTimer += delta;
            if (afkTimer >= 1.0f) autoAction();
        }

        if (messageTimer > 0) messageTimer -= delta;
    }
}