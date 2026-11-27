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

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

import javax.swing.JFrame;
import javax.swing.JPanel;
 
/**
 * Top-level window. Its only job now is to own the CardLayout that swaps
 * between the menu and the game — no game logic, no manual paint() override.
 */
public class GameWindow extends JFrame {
	private static final long serialVersionUID = 1L;
 
	private static final String MENU_CARD = "menu";
	private static final String GAME_CARD = "game";
 
	private final CardLayout cardLayout = new CardLayout();
	private final JPanel cards = new JPanel(cardLayout);
	private final GamePanel gamePanel = new GamePanel(this::onReturnToMenu);
	private MenuPanel menuPanel;
 
	public GameWindow(int width, int height, Color background) {
		super("Recycle Wave");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 
		menuPanel = new MenuPanel(this::onPlay, background);
		gamePanel.setBackground(background);
		gamePanel.setPreferredSize(new Dimension(width, height));
		menuPanel.setPreferredSize(gamePanel.getPreferredSize());
 
		cards.add(menuPanel, MENU_CARD);
		cards.add(gamePanel, GAME_CARD);
 
		setContentPane(cards);
		cardLayout.show(cards, MENU_CARD);
 
		pack();
		centerOnScreen();
	}
 
	/**
	 * Centers the window within the screen's usable bounds — i.e. excluding
	 * the Mac menu bar/Dock, Windows taskbar, or Linux panels, whatever their
	 * actual reserved size happens to be on this machine.
	 */
	private void centerOnScreen() {
		Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
		int x = usable.x + (usable.width - getWidth()) / 2;
		int y = usable.y + (usable.height - getHeight()) / 2;
		setLocation(x, y);
	}
 
	/** Called by MenuPanel when the player clicks the play button on the title screen. */
	private void onPlay(String difficulty) {
		cardLayout.show(cards, GAME_CARD);
		gamePanel.startRun(difficulty);
	}
 
	/** Called by GamePanel when the player clicks the recycle bin on the win screen. */
	private void onReturnToMenu() {
		cardLayout.show(cards, MENU_CARD);
		menuPanel.reset();
	}
}
