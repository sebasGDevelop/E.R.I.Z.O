package dev.erizo.firewall.client.mission;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** How the mission overlay looks: its text, buttons, panel and the dimming over the paused match. */
public record OverlayLook(Label.LabelStyle text, TextButton.TextButtonStyle button, Drawable panel, Drawable dim) {
}
