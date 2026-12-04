package com.nexcore.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * Окно правил NexCore. Показывается, пока текущая версия документа не принята
 * (см. {@link RulesManager}). Палитра взята из NexUI, сам ClickGUI не меняется.
 */
public class RulesScreen extends Screen {

	private static final int WIN_W = 400;
	private static final int WIN_H = 400;
	private static final int PAD = 10;
	private static final int TITLE_H = 22;
	private static final int BUTTON_H = 20;
	/** Нижняя зона: подсказка + флажок согласия + две кнопки. */
	private static final int FOOTER_H = 58;

	/** Абзацы правил. Пустая строка — разделитель между блоками. */
	private static final String[] PARAGRAPHS = {
			"NexCore — Official Rules",
			"",
			"1. NexCore is an independent, unofficial project for Minecraft Java Edition.",
			"2. NexCore is not affiliated with Mojang Studios or Microsoft.",
			"3. Users must follow the rules of the multiplayer servers they join.",
			"4. Users are responsible for how they use NexCore.",
			"5. Do not use NexCore to harass, threaten, or intentionally harm other players.",
			"6. Download NexCore only from official project sources. Never disable system security for it.",
			"7. Respect the privacy of developers and users. Do not attempt to expose confidential team information.",
			"8. NexCore features and rules may change in future updates.",
			"9. By accepting these rules, you confirm that you have read and agree to follow them.",
			"",
			"Team Privacy & Confidentiality",
			"",
			"Information about the private development team and its members is confidential.",
			"The project is developed independently under the authority of Riddle Hacker.",
			"Please respect the privacy of everyone involved.",
			"",
			"Thank you for choosing NexCore!",
	};

	private final List<Module> modules;
	private final List<FormattedCharSequence> lines = new ArrayList<>();
	/** Флаг «строка является заголовком блока» — нужен для акцентного цвета. */
	private final List<Boolean> headings = new ArrayList<>();

	private CheckWidget agreeBox;
	private AcceptButton acceptButton;
	private DeclineButton declineButton;

	/** Геометрия пересчитывается в init(): окно подстраивается под размер экрана. */
	private int winX;
	private int winY;
	private int winW;
	private int winH;
	private int textX;
	private int textY;
	private int textW;
	private int textH;
	private int firstVisibleLine;
	private int visibleLines;

	public RulesScreen(List<Module> modules) {
		super(Component.literal("NexCore Rules"));
		this.modules = modules;
	}

	@Override
	protected void init() {
		super.init();
		// На низких/узких экранах окно сжимается, чтобы кнопки всегда остались доступны.
		winW = Math.min(WIN_W, width - 16);
		winH = Math.min(WIN_H, height - 16);
		winX = (width - winW) / 2;
		winY = Math.max(8, (height - winH) / 2);
		textX = winX + PAD;
		textY = winY + TITLE_H;
		textW = winW - PAD * 2;
		textH = Math.max(font.lineHeight, winH - TITLE_H - FOOTER_H);

		wrapText();
		// Отрисовка начинается на 4px ниже верхней границы поля, поэтому в деление
		// закладываем нижний отступ: иначе последняя видимая строка вылезает за поле
		// и наезжает на подсказку под ним.
		visibleLines = Math.max(1, (textH - 8) / font.lineHeight);
		firstVisibleLine = clampScroll(firstVisibleLine);

		int footerY = textY + textH + 2;
		int boxY = footerY + font.lineHeight + 4;
		int buttonY = boxY + CheckWidget.ROW_H + 4;

		agreeBox = new CheckWidget(textX, boxY, textW, "I have read and agree to the rules", this::refreshButtons);
		int halfW = (textW - PAD) / 2;
		acceptButton = new AcceptButton(textX, buttonY, halfW, BUTTON_H);
		declineButton = new DeclineButton(textX + halfW + PAD, buttonY, halfW, BUTTON_H);

		addRenderableWidget(agreeBox);
		addRenderableWidget(acceptButton);
		addRenderableWidget(declineButton);

		refreshButtons();
	}

	/** Переносит абзацы по ширине окна, чтобы ни одна строка не обрезалась. */
	private void wrapText() {
		lines.clear();
		headings.clear();
		for (String paragraph : PARAGRAPHS) {
			if (paragraph.isEmpty()) {
				lines.add(FormattedCharSequence.EMPTY);
				headings.add(Boolean.FALSE);
				continue;
			}
			boolean heading = paragraph.equals(PARAGRAPHS[0]) || paragraph.startsWith("Team Privacy");
			List<FormattedCharSequence> wrapped = font.split(Component.literal(paragraph), textW - 8);
			for (int i = 0; i < wrapped.size(); i++) {
				lines.add(wrapped.get(i));
				// Акцентом красим только первую строку заголовка.
				headings.add(heading && i == 0);
			}
		}
	}

	private int maxScroll() {
		return Math.max(0, lines.size() - visibleLines);
	}

	private int clampScroll(int value) {
		return Math.max(0, Math.min(maxScroll(), value));
	}

	/**
	 * Accept активен только когда документ листан до конца и стоит флажок согласия.
	 * Прокрутка подтверждает лишь то, что текст открыли до конца, — не то, что его прочли.
	 */
	private void refreshButtons() {
		if (acceptButton != null) {
			acceptButton.active = atBottom() && agreeBox != null && agreeBox.checked;
		}
	}

	private boolean atBottom() {
		return firstVisibleLine >= maxScroll();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		// Без ванильного затемнения и блюра: как в NexUI, чтобы читалась реальная альфа окна.
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		drawWindow(g);
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	private void drawWindow(GuiGraphicsExtractor g) {
		// Тень в два слоя — как у панелей NexUI, чтобы окно «парило» над игрой.
		g.fill(winX - 3, winY + 3, winX + winW + 3, winY + winH + 4, NexUI.COL_SHADOW);
		g.fill(winX - 2, winY + 1, winX + winW + 2, winY + winH + 2, NexUI.COL_SHADOW);
		g.fill(winX, winY, winX + winW, winY + winH, NexUI.COL_BG);
		g.fill(winX, winY, winX + winW, winY + 1, NexUI.COL_FRAME);
		g.fill(winX, winY + winH - 1, winX + winW, winY + winH, NexUI.COL_FRAME);
		g.fill(winX, winY, winX + 1, winY + winH, NexUI.COL_FRAME);
		g.fill(winX + winW - 1, winY, winX + winW, winY + winH, NexUI.COL_FRAME);

		g.text(font, "NexCore — Official Rules", textX, winY + 6, NexUI.COL_TEXT_ON);
		String version = "v" + RulesManager.RULES_VERSION;
		g.text(font, version, winX + winW - PAD - font.width(version), winY + 6, NexUI.COL_TEXT_OFF);

		// Поле текста правил.
		g.fill(textX, textY, textX + textW, textY + textH, NexUI.COL_TITLE);
		int y = textY + 4;
		int last = Math.min(lines.size(), firstVisibleLine + visibleLines);
		for (int i = firstVisibleLine; i < last; i++) {
			FormattedCharSequence line = lines.get(i);
			if (line != FormattedCharSequence.EMPTY) {
				g.text(font, line, textX + 4, y, headings.get(i) ? NexUI.COL_FRAME : 0xffe0d0c0);
			}
			y += font.lineHeight;
		}
		drawScrollbar(g);

		// Подсказка о том, что ещё нужно сделать для Accept.
		String hint = hint();
		if (!hint.isEmpty()) {
			g.text(font, hint, textX, textY + textH + 2, 0xa8e0a080);
		}
	}

	private String hint() {
		if (!atBottom()) {
			return "Scroll to the end of the rules to continue";
		}
		if (agreeBox == null || !agreeBox.checked) {
			return "Tick the box to enable Accept";
		}
		return "";
	}

	private void drawScrollbar(GuiGraphicsExtractor g) {
		int total = lines.size();
		if (total <= visibleLines) {
			return;
		}
		int trackX = textX + textW - 4;
		g.fill(trackX, textY, trackX + 3, textY + textH, 0x4d000000);
		int thumbH = Math.max(12, (int) ((long) textH * visibleLines / total));
		float ratio = maxScroll() == 0 ? 0f : (float) firstVisibleLine / maxScroll();
		int thumbY = textY + (int) (ratio * (textH - thumbH));
		g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, NexUI.COL_FRAME);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (mouseX >= textX && mouseX <= textX + textW && mouseY >= textY && mouseY <= textY + textH) {
			return scrollBy(vertical > 0 ? -3 : 3);
		}
		return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.keycode();
		if (key == InputConstants.KEY_UP) {
			return scrollBy(-1);
		}
		if (key == InputConstants.KEY_DOWN) {
			return scrollBy(1);
		}
		if (key == InputConstants.KEY_PAGEUP) {
			return scrollBy(-visibleLines);
		}
		if (key == InputConstants.KEY_PAGEDOWN) {
			return scrollBy(visibleLines);
		}
		if (key == InputConstants.KEY_HOME) {
			return scrollBy(-lines.size());
		}
		if (key == InputConstants.KEY_END) {
			return scrollBy(lines.size());
		}
		return super.keyPressed(event);
	}

	private boolean scrollBy(int step) {
		int next = clampScroll(firstVisibleLine + step);
		if (next != firstVisibleLine) {
			firstVisibleLine = next;
			refreshButtons();
		}
		return true;
	}

	/** Esc не должен обходить согласие: выход — только через Decline. */
	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void accept() {
		RulesManager.saveAccepted();
		// setScreen(null) сам вернёт TitleScreen вне мира и игровой HUD внутри мира.
		if (minecraft != null && minecraft.gui != null) {
			minecraft.gui.setScreen(null);
		}
	}

	private void decline() {
		if (minecraft != null) {
			minecraft.stop();
		}
	}

	/** Флажок согласия в палитре интерфейса: ванильный Checkbox выглядел бы чужеродно. */
	private static final class CheckWidget extends AbstractWidget {
		static final int ROW_H = 12;
		private static final int BOX = 9;

		private final String label;
		private final Runnable onChange;
		boolean checked;

		CheckWidget(int x, int y, int w, String label, Runnable onChange) {
			super(x, y, w, ROW_H, Component.literal(label));
			this.label = label;
			this.onChange = onChange;
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			checked = !checked;
			playButtonClickSound(Minecraft.getInstance().getSoundManager());
			onChange.run();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
			Font font = Minecraft.getInstance().font;
			int x = getX();
			int y = getY();
			int boxY = y + (height - BOX) / 2;
			g.fill(x, boxY, x + BOX, boxY + BOX, checked ? NexUI.COL_BTN_ON : NexUI.COL_BTN);
			g.fill(x, boxY, x + BOX, boxY + 1, NexUI.COL_FRAME);
			g.fill(x, boxY + BOX - 1, x + BOX, boxY + BOX, NexUI.COL_FRAME);
			g.fill(x, boxY, x + 1, boxY + BOX, NexUI.COL_FRAME);
			g.fill(x + BOX - 1, boxY, x + BOX, boxY + BOX, NexUI.COL_FRAME);
			if (checked) {
				// Пиксельная галочка.
				g.fill(x + 2, boxY + 4, x + 3, boxY + 6, NexUI.COL_TEXT_ON);
				g.fill(x + 3, boxY + 5, x + 4, boxY + 6, NexUI.COL_TEXT_ON);
				g.fill(x + 4, boxY + 3, x + 5, boxY + 5, NexUI.COL_TEXT_ON);
				g.fill(x + 5, boxY + 2, x + 6, boxY + 4, NexUI.COL_TEXT_ON);
				g.fill(x + 6, boxY + 1, x + 7, boxY + 3, NexUI.COL_TEXT_ON);
			}
			g.text(font, label, x + BOX + 5, y + (height - font.lineHeight) / 2,
					checked ? NexUI.COL_TEXT_ON : NexUI.COL_TEXT_OFF);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {}
	}

	/** Accept: серая и некликабельная, пока текст не листан до конца или не стоит флажок. */
	private final class AcceptButton extends AbstractWidget {

		AcceptButton(int x, int y, int w, int h) {
			super(x, y, w, h, Component.literal("Accept"));
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			accept();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
			Font font = Minecraft.getInstance().font;
			int x = getX();
			int y = getY();
			boolean on = active;
			g.fill(x, y, x + width, y + height,
					on ? (isHoveredOrFocused() ? NexUI.COL_BTN_ON : NexUI.COL_BTN) : NexUI.COL_BTN);
			g.fill(x, y, x + width, y + 1, on ? NexUI.COL_FRAME : 0x66553311);
			g.fill(x, y + height - 1, x + width, y + height, on ? NexUI.COL_FRAME : 0x66553311);
			String label = "Accept";
			g.text(font, label, x + (width - font.width(label)) / 2,
					y + (height - font.lineHeight) / 2, on ? NexUI.COL_TEXT_ON : 0x80887766);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {}
	}

	/** Decline: выход из клиента без принятия правил. */
	private final class DeclineButton extends AbstractWidget {

		DeclineButton(int x, int y, int w, int h) {
			super(x, y, w, h, Component.literal("Decline & Quit"));
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			decline();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
			int x = getX();
			int y = getY();
			g.fill(x, y, x + width, y + height, isHoveredOrFocused() ? 0xd95a1212 : NexUI.COL_BTN);
			g.fill(x, y, x + width, y + 1, 0x88cc3333);
			g.fill(x, y + height - 1, x + width, y + height, 0x88cc3333);
			String label = "Decline & Quit";
			Font font = Minecraft.getInstance().font;
			g.text(font, label, x + (width - font.width(label)) / 2,
					y + (height - font.lineHeight) / 2, 0xffddbbbb);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {}
	}
}
