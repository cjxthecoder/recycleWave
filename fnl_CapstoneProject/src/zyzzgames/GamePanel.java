/*
 * Copyright (c) 2022, 2026, Team Zyzz and/or its affiliates, All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.
 * 
 * Please contact danielcheng2200@gmail.com if you need additional information
 * or have any questions.
 * 
 * Current Version: 1.9
 */

package zyzzgames;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Owns the actual gameplay: the level, the player, the fixed-timestep update
 * loop, and the RUNNING/PAUSED/GAME_OVER state machine. Rendering goes through
 * paintComponent() so Swing's own double buffering is used instead of the
 * manual Image/Graphics back buffer the original paint() override built by hand.
 */
public class GamePanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final long START_PAUSE_TIME = (long) 1e9 / 2;
	private static final long FAIL_PAUSE_TIME = (long) 1e9;
	private static final int FPS = 200;
	private static final long NANO_PER_FRAME = (long) 1e9 / FPS;

	private final LevelEditor lvl;
	private final RunningPlayer runP;
	private final Runnable onReturnToMenu;

	private GameSound gs;
	private float speed;
	private String difficultyLabel;
	private Timer timer;

	private long lastTick;
	private long accumulator;
	private boolean trackStopped;

	private GameState state;
	private GameState stateBeforePause;

	public GamePanel(Runnable onReturnToMenu) {
		this.onReturnToMenu = onReturnToMenu;
		setFocusable(true);

		lvl = new LevelEditor(false, true);
		runP = new RunningPlayer(-GameConstants.PLAYER_HITBOX, GameConstants.GROUND - GameConstants.PLAYER_HITBOX,
				GameConstants.CUBE, GameConstants.UP, GameConstants.THREE_TIMES, false, true, lvl);

		addKeyListener(new InputListener(runP));
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
					togglePause();
				}
			}
		});

		MouseAdapter recycleBinListener = new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (isOverRecycleBin(e.getPoint())) {
					returnToMenu();
				}
			}

			@Override
			public void mouseMoved(MouseEvent e) {
				setCursor(isOverRecycleBin(e.getPoint())
						? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
						: Cursor.getDefaultCursor());
			}
		};
		addMouseListener(recycleBinListener);
		addMouseMotionListener(recycleBinListener);
	}

	private boolean isOverRecycleBin(Point p) {
		return runP.gameIsWon() && lvl.getRecycleBinBounds().contains(p);
	}

	/** Click handler for the recycle bin on the win screen: fully resets the run and hands control back to the menu. */
	private void returnToMenu() {
		if (timer != null) {
			timer.stop();
		}
		if (gs != null) {
			gs.stopMusic();
		}
		setCursor(Cursor.getDefaultCursor());
		runP.resetForNewGame();
		onReturnToMenu.run();
	}

	/** Called by GameWindow once the player picks a difficulty and hits Play. */
	public void startRun(String difficulty) {
		this.difficultyLabel = difficulty;
		this.gs = new GameSound("48000/574484_F-777---Sonic-Blaster_48000.wav");
		this.speed = GameConstants.DIFF_VAL.get(difficulty);
		runP.setFullScore(runP.getFullScore() * speed);

		trackStopped = false;
		state = GameState.COUNTDOWN;
		lastTick = System.nanoTime();
		accumulator = 0;

		if (timer != null) {
			timer.stop();
		}
		timer = new Timer(1, e -> tick());
		timer.start();

		setCursor(Cursor.getDefaultCursor());
		requestFocusInWindow();
	}

	/** Freezes/resumes the update loop. Wire this to a pause button or key. */
	public void togglePause() {
		if (state == GameState.PAUSED) {
			state = stateBeforePause;
			// Don't let the frozen time count as elapsed once we resume.
			lastTick = System.nanoTime();
		} else if (state == GameState.RUNNING || state == GameState.COUNTDOWN) {
			stateBeforePause = state;
			state = GameState.PAUSED;
		}
		repaint();
	}

	public boolean isPaused() {
		return state == GameState.PAUSED;
	}

	private void tick() {
		long now = System.nanoTime();
		long delta = now - lastTick;
		lastTick = now;

		if (state == GameState.PAUSED) {
			// Still redraw (in case of an overlay animation later) but never
			// touch the accumulator, so no simulation time is "banked" while paused.
			return;
		}

		accumulator += delta;

		if (state == GameState.COUNTDOWN) {
			updateCountdown();
		} else if (state == GameState.RUNNING) {
			updateRunning();
		} else if (state == GameState.GAME_OVER) {
			updateGameOver();
		}

		repaint();
	}

	private void updateCountdown() {
		if (accumulator >= START_PAUSE_TIME) {
			state = GameState.RUNNING;
			accumulator = 0;
		}
	}

	private void updateRunning() {
		if (runP.isMusicStart()) {
			gs.startMusic(38.4F);
			runP.setMusicStart(false);
			runP.setFirstAttempt(false);
		}

		while (accumulator >= NANO_PER_FRAME && !runP.gameIsOver()) {
			if (!runP.gameIsWon()) {
				runP.update(speed);
			}
			accumulator -= NANO_PER_FRAME;
		}

		if (runP.gameIsOver()) {
			runP.setAlive(false);
			if (!trackStopped) {
				runP.stopTrack(gs);
				trackStopped = true;
			}
			state = GameState.GAME_OVER;
			accumulator = 0;
		}
	}

	private void updateGameOver() {
		if (accumulator >= FAIL_PAUSE_TIME) {
			runP.resetFields(false);
			runP.setMusicStart(true);
			trackStopped = false;
			accumulator = 0;
			state = GameState.RUNNING;
		}
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;

		drawGameGraphics(g2);

		if (state == GameState.PAUSED) {
			drawPauseOverlay(g2);
		}
	}

	private void drawGameGraphics(Graphics2D g) {
		lvl.drawGround(g, Color.CYAN, getWidth());
		lvl.drawCeiling(g, Color.CYAN, getWidth());
		lvl.drawBlocks(g, Color.BLUE, GameConstants.BLK);
		lvl.drawNormalGravityPortals(g, Color.GREEN, GameConstants.NGP);
		lvl.drawFlippedGravityPortals(g, Color.GREEN, GameConstants.FGP);
		lvl.drawNormalSizePortals(g, Color.GREEN, GameConstants.NSP);
		lvl.drawMiniSizePortals(g, Color.GREEN, GameConstants.MSP);
		lvl.drawWavePortals(g, Color.GREEN, GameConstants.WVP);
		lvl.drawCubePortals(g, Color.GREEN, GameConstants.CBP);
		lvl.drawSlopes(g, GameConstants.CORAL_PINK, Color.RED, GameConstants.GS, GameConstants.CS);
		lvl.drawSawblades(g, Color.RED, GameConstants.SB);
		lvl.drawSpeedPortals(g, Color.GREEN, difficultyLabel);
		lvl.drawWaveTrail(g, GameConstants.PLASTIC_BLUE);
		lvl.drawPlayer(g, Color.RED, runP);
		lvl.drawProgressBar(g, GameConstants.FINISH_LINE, Color.BLACK, GameConstants.PLASTIC_BLUE);
	}

	private void drawPauseOverlay(Graphics2D g) {
		g.setColor(new Color(0, 0, 0, 150));
		g.fillRect(0, 0, getWidth(), getHeight());
		g.setColor(Color.WHITE);
		TextUtils.drawCenteredText(g, "Paused", 64, 2.0);
	}
}
