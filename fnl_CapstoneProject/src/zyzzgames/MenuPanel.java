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
import java.awt.Dimension;
 
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.function.Consumer;
 
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
 
/**
 * The title/menu screen. Owns nothing about the game loop — it just reports
 * the chosen difficulty back to whoever constructed it via the onPlay callback.
 */
public class MenuPanel extends JPanel {
	private static final long serialVersionUID = 1L;
 
	private static final String[] DIFFICULTIES = { "Easy", "Medium", "Hard", "Insane", "Extreme", "Impossible" };
 
	private final JComboBox<String> comboBox;
	private final JButton play;
 
	public MenuPanel(Consumer<String> onPlay, Color background) {
		setLayout(new FlowLayout());
		setBackground(background);
 
		play = new JButton("Play");
		play.setPreferredSize(new Dimension(120, 40));
		play.setFocusable(false);
 
		comboBox = new JComboBox<>(DIFFICULTIES);
		comboBox.setFocusable(false);
 
		play.addActionListener(e -> {
			play.setEnabled(false);
			comboBox.setEnabled(false);
			onPlay.accept((String) comboBox.getSelectedItem());
		});
 
		add(play);
		add(comboBox);
	}
 
	/** Re-enables Play/difficulty selection. Called when returning here from a completed run. */
	public void reset() {
		play.setEnabled(true);
		comboBox.setEnabled(true);
	}
 
	@Override
	protected void paintComponent(Graphics g) {
		// super.paintComponent handles Swing's own double buffering — no manual
		// Image/Graphics back-buffer needed like the original paint() override had.
		super.paintComponent(g);
		drawGameTitle((Graphics2D) g);
	}
 
	private void drawGameTitle(Graphics2D g) {
		TextUtils.drawCenteredText(g, "Recycle Wave", 96, 1.5);
	}
}
