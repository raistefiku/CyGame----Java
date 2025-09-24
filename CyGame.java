package hw2;

/**
 * Model of a Monopoly-like game. Two players take turns
 * rolling dice to move around a board. The game ends
 * when one of the players has at least MONEY_TO_WIN
 * money or one of the players goes bankrupt (they have
 * negative money).
 * 
 * @author Rais Tefiku
 */
public class CyGame {
	/**
	 * The endzone square type.
	 */
	public static final int ENDZONE = 0;
	/**
	 * The CyTown square type.
	 */
	public static final int CYTOWN = 1;
	/**
	 * The pay rent square type.
	 */
	public static final int PAY_RENT = 2;
	/**
	 * The fall behind square type.
	 */
	public static final int FALL_BEHIND = 3;
	/**
	 * The blizzard square type.
	 */
	public static final int BLIZZARD = 4;
	/**
	 * The pass class square type.
	 */
	public static final int PASS_CLASS = 5;
	/**
	 * Points awarded when landing on or passing over the endzone square.
	 */
	public static final int ENDZONE_PRIZE = 200;
	/**
	 * The standard rent payed to the other player when landing on a
	 * pay rent square.
	 */
	public static final int STANDARD_RENT_PAYMENT = 80;
	/**
	 * The cost to by CyTown.
	 */
	public static final int CYTOWN_COST = 200;
	/**
	 * The amount of money required to win.
	 */
	public static final int MONEY_TO_WIN = 400;


	// TODO: EVERTHING ELSE
	// Note that this code will not compile until you have put in stubs for all
	// the required methods.

    // Game state variables
    private int numSquares;           // Total number of squares on the board
    private int currentPlayer;        // Current player's turn (1 or 2)
    private int[] playerPositions;    // Positions of players on the board
    private int[] playerMoney;        // Money each player has
    private boolean[] ownsCyTown;     // Ownership of CyTown (true if owned)

    /**
     *
     * @param numSquares   Number of squares on the board.
     * @param startingMoney Starting money for each player.
     */
    public CyGame(int numSquares, int startingMoney) {
        this.numSquares = numSquares;
        this.currentPlayer = 1; // Player 1 starts first
        this.playerPositions = new int[]{0, 0}; // Both players start at square 0
        this.playerMoney = new int[]{startingMoney, startingMoney};
        this.ownsCyTown = new boolean[]{false, false}; // No one owns CyTown initially
    }

    /**
     * Returns the current player number (1 or 2).
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the other player's number.
     */
    public int getOtherPlayer() {
        if (currentPlayer == 1) {
            return 2;
        } else {
            return 1;
        }
    }

    /**
     *
     * @param player Player number
     * @return Square number the player is on.
     */
    public int getPlayerSquare(int player) {
        return playerPositions[player - 1];
    }

    /**
     *
     * @param player Player number
     * @return Amount of money the player has.
     */
    public int getPlayerMoney(int player) {
        return playerMoney[player - 1];
    }

    /**
     * Checks if Player 1 owns CyTown.
     */
    public boolean isPlayer1CyTownOwner() {
        return ownsCyTown[0];
    }

    /**
     * Checks if Player 2 owns CyTown.
     */
    public boolean isPlayer2CyTownOwner() {
        return ownsCyTown[1];
    }

    /**
     * Checks if the game has ended (win or bankruptcy).
     */
    public boolean isGameEnded() {
        if (playerMoney[0] >= MONEY_TO_WIN || playerMoney[1] >= MONEY_TO_WIN) {
            return true;
        }
        if (playerMoney[0] < 0 || playerMoney[1] < 0) {
            return true;
        }
        return false;
    }

    /**
     * Ends the current player's turn and switches to the other player.
     */
    public void endTurn() {
        if (currentPlayer == 1) {
            currentPlayer = 2;
        } else {
            currentPlayer = 1;
        }
    }

    /**
     * Determines the type of a square based on its position.
     */
    public int getSquareType(int square) {
        if (square == 0) {
            return ENDZONE;
        } else if (square == numSquares - 1) {
            return CYTOWN;
        } else if (square % 5 == 0) {
            return PAY_RENT;
        } else if (square % 7 == 0 || square % 11 == 0) {
            return FALL_BEHIND;
        } else if (square % 3 == 0) {
            return BLIZZARD;
        } else {
            return PASS_CLASS;
        }
    }

    /**
     * Applies the effect of landing on a specific square.
     */
    private void applySquareEffect(int playerIdx) {
        int position = playerPositions[playerIdx];
        int squareType = getSquareType(position);

        if (squareType == FALL_BEHIND) {
            // Move back one square (but not below square 0)
            if (position > 0) {
                playerPositions[playerIdx] -= 1;
            }
        } else if (squareType == PASS_CLASS) {
            // Move forward by up to four squares
            position += 4;
            if (position >= numSquares) {
                // If crossing endzone, award prize
                playerMoney[playerIdx] += ENDZONE_PRIZE;
                position %= numSquares; // Wrap around the board
            }
            playerPositions[playerIdx] = position;
        } else if (squareType == PAY_RENT) {
            // Pay rent to the other player
            int rentMultiplier = 1;

            if (ownsCyTown[getOtherPlayer() - 1]) {
                rentMultiplier = 2;
            }

            int rent = rentMultiplier * STANDARD_RENT_PAYMENT;

            playerMoney[playerIdx] -= rent;                 // Deduct rent from current player
            playerMoney[getOtherPlayer() - 1] += rent;      // Add rent to other player's money
        }
        // Other square types have no additional effect here
    }

    /**
     * Rolls a dice and moves the current player's piece.
     *
     * @param value The roll value (number of spaces to move).
     */
    public void roll(int value) {
        if (isGameEnded()) {
            return;
        }

        int playerIdx = currentPlayer - 1; // Array index for current player
        int position = playerPositions[playerIdx];

        // Check for blizzard: skip turn on even rolls
        if (getSquareType(position) == BLIZZARD && value % 2 == 0) {
            endTurn();
            return;
        }

        // Move forward and check for crossing endzone
        position += value;

        if (position >= numSquares) {
            playerMoney[playerIdx] += ENDZONE_PRIZE; // Award prize for crossing endzone
            position %= numSquares;                 // Wrap around the board
        }

        playerPositions[playerIdx] = position;

        // Apply effects of landing on the new square
        applySquareEffect(playerIdx);

        // End turn unless landing on CyTown
        if (getSquareType(playerPositions[playerIdx]) != CYTOWN) {
            endTurn();
        }
    }

    /**
     * Allows the current player to buy CyTown if they land on it and it's available.
     */
    public void buyCyTown() {
        if (isGameEnded()) {
            return;
        }

        int playerIdx = currentPlayer - 1;

        if (getSquareType(playerPositions[playerIdx]) == CYTOWN &&
                !ownsCyTown[0] && !ownsCyTown[1]) { // CyTown must be unowned

            if (playerMoney[playerIdx] >= CYTOWN_COST) {   // Check if player can afford it
                ownsCyTown[playerIdx] = true;             // Set ownership
                playerMoney[playerIdx] -= CYTOWN_COST;   // Deduct cost from player's money
            }
        }
        
		endTurn();
	}

	/**
	 * Returns a one-line string representation of the game state.
	 */
	public String toString() {
		String fmt = "Player 1%s: (%d, %b, $%d) Player 2%s: (%d, %b, $%d)";
		String player1Turn = "";
		String player2Turn = "";
		if (getCurrentPlayer() == 1) {
			player1Turn = "*";
		} else {
			player2Turn = "*";
		}
		return String.format(fmt,
				player1Turn, getPlayerSquare(1), isPlayer1CyTownOwner(), getPlayerMoney(1),
				player2Turn, getPlayerSquare(2), isPlayer2CyTownOwner(), getPlayerMoney(2));
	}
}
