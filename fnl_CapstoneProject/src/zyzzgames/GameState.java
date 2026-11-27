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

/**
 * Explicit states for a single run, so "paused" is a real state instead of
 * a boolean layered on top of the update loop.
 *
 * MENU is intentionally not included here — that's a separate card
 * (MenuPanel) that GamePanel doesn't need to know about.
 */
public enum GameState {
	/** Brief pause before the run actually starts (matches the original START_PAUSE_TIME beat). */
	COUNTDOWN,
	/** Physics/update loop is advancing. */
	RUNNING,
	/** Update loop is frozen; rendering still happens so the overlay can be drawn. */
	PAUSED,
	/** Player died; waiting out FAIL_PAUSE_TIME before resetting and resuming. */
	GAME_OVER
}
