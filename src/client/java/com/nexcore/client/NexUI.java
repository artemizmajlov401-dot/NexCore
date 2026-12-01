package com.nexcore.client;

import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * ClickGUI из отдельных окон — по одному на категорию.
 * Все элементы — настоящие виджеты (AbstractWidget), клики отдаёт им сама игра.
 */
public class NexUI extends Screen {

	private static final int WIN_W = 132;
	private static final int TITLE_H = 16;
	private static final int ROW_H = 16;
	private static final int PAD = 4;
	private static final int STEP_W = 12;

	static final int COL_FRAME = 0xffff5a1e;
	static final int COL_SHADOW = 0x59000000;
	static final int COL_TITLE = 0xd9330a05;
	static final int COL_BG = 0x990c0808;
	static final int COL_BTN = 0x8c241008;
	static final int COL_BTN_HOVER = 0xd95a2c12;
	static final int COL_BTN_ON = 0xe6b54a12;
	static final int COL_TEXT_ON = 0xffffe8c8;
	static final int COL_TEXT_OFF = 0xffe0a080;
	static final int COL_ON = 0xff3fd46a;
	static final int COL_OFF = 0xffd4534f;

	private static final int[][] START_POS = {
			{ 16, 16 },
			{ 156, 16 },
			{ 296, 16 },
			{ 436, 16 },
			{ 16, 240 },
			{ 156, 240 },
	};

	private static final String BRAND = "NexCore by Riddle Hacker";
	/** Выезд окон: длительность одного окна и пауза между соседними, сек. */
	private static final double ANIM_DURATION = 0.25;
	private static final double ANIM_STAGGER = 0.05;
	private static final int ANIM_SLIDE = 170;

	private final List<Module> modules;
	private final List<Panel> panels = new ArrayList<>();
	private long openTime;
	private boolean animating = true;

	public NexUI(List<Module> modules) {
		super(Component.literal("NexCore"));
		this.modules = modules;
	}

	@Override
	protected void init() {
		super.init();
		panels.clear();
		NexUICategory[] cats = NexUICategory.values();
		for (int i = 0; i < cats.length; i++) {
			int px = i < START_POS.length ? START_POS[i][0] : 20 + i * 140;
			int py = i < START_POS.length ? START_POS[i][1] : 20;
			px = Math.max(4, Math.min(px, width - WIN_W - 4));
			py = Math.max(4, Math.min(py, height - 80));
			Panel panel = new Panel(cats[i], px, py);
			panels.add(panel);
			panel.build();
		}
		// При повторном init (ресайз окна) анимация уже сыграна — панели остаются на местах.
		if (animating) {
			for (Panel p : panels) {
				p.appliedOffset = -ANIM_SLIDE;
				p.moveBy(-ANIM_SLIDE, 0);
			}
			openTime = System.nanoTime();
		}
	}

	private final class Panel {
		final NexUICategory category;
		int x, y;
		int height;
		final List<AbstractWidget> widgets = new ArrayList<>();
		boolean dragging;
		double lastX, lastY;
		/** Смещение по X, уже применённое к виджетам, — нужно, чтобы анимация не «дрожала». */
		int appliedOffset;

		Panel(NexUICategory category, int x, int y) {
			this.category = category;
			this.x = x;
			this.y = y;
		}

		List<Module> modulesOfCategory() {
			List<Module> out = new ArrayList<>();
			for (Module m : modules) {
				if (m.getUICategory() == category) {
					out.add(m);
				}
			}
			return out;
		}

		void build() {
			widgets.clear();
			List<Module> list = modulesOfCategory();
			height = TITLE_H + PAD * 2 + list.size() * ROW_H;

			widgets.add(addRenderableWidget(new TitleBar(this)));

			int rowY = y + TITLE_H + PAD;
			for (Module m : list) {
				int rowX = x + PAD;
				boolean withSteps = m.hasValue();
				boolean withAction = m.hasAction();
				int buttons = (withSteps ? 2 : 0) + (withAction ? 1 : 0);
				int rowW = WIN_W - PAD * 2;
				int btnW = rowW - buttons * (STEP_W + 2);

				widgets.add(addRenderableWidget(new ModuleButton(m, rowX, rowY, btnW, ROW_H - 2)));
				rowX += btnW + 2;
				if (withSteps) {
					widgets.add(addRenderableWidget(new StepButton(m, rowX, rowY, STEP_W, ROW_H - 2, false)));
					rowX += STEP_W + 2;
					widgets.add(addRenderableWidget(new StepButton(m, rowX, rowY, STEP_W, ROW_H - 2, true)));
					rowX += STEP_W + 2;
				}
				if (withAction) {
					widgets.add(addRenderableWidget(new ActionButton(m, rowX, rowY, STEP_W, ROW_H - 2)));
				}
				rowY += ROW_H;
			}
		}

		/** Тянем окно целиком: сдвигаем каждый его виджет. */
		void moveBy(int dx, int dy) {
			x += dx;
			y += dy;
			for (AbstractWidget w : widgets) {
				w.setX(w.getX() + dx);
				w.setY(w.getY() + dy);
			}
		}
	}

	/** Полоса заголовка: за неё окно перетаскивается мышкой. */
	private static final class TitleBar extends AbstractWidget {
		private final Panel panel;

		TitleBar(Panel panel) {
			super(panel.x, panel.y, WIN_W, TITLE_H, Component.literal(panel.category.getTitle()));
			this.panel = panel;
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			panel.dragging = true;
			panel.lastX = event.x();
			panel.lastY = event.y();
			return true;
		}

		@Override
		public boolean mouseReleased(MouseButtonEvent event) {
			panel.dragging = false;
			return true;
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
			Font font = Minecraft.getInstance().font;
			int x = getX();
			int y = getY();
			g.fill(x, y, x + width, y + height, panel.dragging ? COL_BTN_ON : COL_TITLE);
			g.text(font, panel.category.getTitle(), x + 5, y + 4, 0xffffe0c0);
			g.fill(x, y, x + width, y + 1, COL_FRAME);
			g.fill(x, y + height - 1, x + width, y + height, COL_FRAME);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {}
	}

	/** Кнопка модуля: клик переключает модуль, цвет и статус перерисовываются сами. */
	private static final class ModuleButton extends AbstractWidget {
		private final Module module;

		ModuleButton(Module module, int x, int y, int w, int h) {
			super(x, y, w, h, Component.literal(module.getName()));
			this.module = module;
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			if (module.isToggleButton()) {
				module.toggle();
			} else {
				module.onAction();
			}
			playButtonClickSound(Minecraft.getInstance().getSoundManager());
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
			Font font = Minecraft.getInstance().font;
			int x = getX();
			int y = getY();
			boolean on = module.isEnabled();
			g.fill(x, y, x + width, y + height,
					on ? COL_BTN_ON : (isHovered() ? COL_BTN_HOVER : COL_BTN));

			// Правая часть строки занята значением/статусом — имя обрезаем под остаток ширины,
			// иначе длинные названия (EntitySpawner) налазят на цифры и кнопки.
			String right = module.hasValue() ? module.getValueText()
					: (module.isToggleButton() ? (on ? "ON" : "OFF") : "");
			int rightW = right.isEmpty() ? 0 : font.width(right);
			int nameMax = width - 8 - rightW;

			g.text(font, clip(font, module.getName(), nameMax), x + 4, y + 3,
					on ? COL_TEXT_ON : COL_TEXT_OFF);
			if (!right.isEmpty()) {
				int rightColor = module.hasValue() || !module.isToggleButton()
						? COL_TEXT_ON : (on ? COL_ON : COL_OFF);
				g.text(font, right, x + width - rightW - 4, y + 3, rightColor);
			}
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {}
	}

	/** Стрелки -/+ для модулей с настраиваемым значением. */
	private static final class StepButton extends AbstractWidget {
		private final Module module;
		private final boolean up;

		StepButton(Module module, int x, int y, int w, int h, boolean up) {
			super(x, y, w, h, Component.literal(up ? "+" : "-"));
			this.module = module;
			this.up = up;
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			if (up) {
				module.stepUp();
			} else {
				module.stepDown();
			}
			playButtonClickSound(Minecraft.getInstance().getSoundManager());
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
			Font font = Minecraft.getInstance().font;
			int x = getX();
			int y = getY();
			g.fill(x, y, x + width, y + height, isHovered() ? COL_BTN_HOVER : COL_BTN);
			String label = up ? "+" : "-";
			g.text(font, label, x + (width - font.width(label)) / 2, y + 3, COL_TEXT_ON);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {}
	}

	/** Кнопка действия «>» для модулей с hasAction() (спавн сущности). */
	private static final class ActionButton extends AbstractWidget {
		private final Module module;

		ActionButton(Module module, int x, int y, int w, int h) {
			super(x, y, w, h, Component.literal(">"));
			this.module = module;
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			module.onAction();
			playButtonClickSound(Minecraft.getInstance().getSoundManager());
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
			Font font = Minecraft.getInstance().font;
			int x = getX();
			int y = getY();
			g.fill(x, y, x + width, y + height, isHovered() ? COL_BTN_HOVER : COL_BTN);
			String label = ">";
			g.text(font, label, x + (width - font.width(label)) / 2, y + 3, COL_TEXT_ON);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {}
	}

	/**
	 * Ванильный Screen рисует под окнами блюр и чёрное затемнение: на нём любой
	 * полупрозрачный фон выглядит глухим чёрным. Отказываемся от затемнения,
	 * чтобы просвечивала игра и была видна реальная альфа панелей.
	 */
	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		// намеренно пусто
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		animate();
		for (Panel p : panels) {
			int bottom = p.y + p.height;
			// Тень в два слоя — окно «парит» над игрой
			g.fill(p.x - 3, p.y + 3, p.x + WIN_W + 3, bottom + 4, COL_SHADOW);
			g.fill(p.x - 2, p.y + 1, p.x + WIN_W + 2, bottom + 2, COL_SHADOW);
			g.fill(p.x, p.y, p.x + WIN_W, bottom, COL_BG);
			g.fill(p.x, p.y, p.x + WIN_W, p.y + 1, COL_FRAME);
			g.fill(p.x, bottom - 1, p.x + WIN_W, bottom, COL_FRAME);
			g.fill(p.x, p.y, p.x + 1, bottom, COL_FRAME);
			g.fill(p.x + WIN_W - 1, p.y, p.x + WIN_W, bottom, COL_FRAME);
		}
		super.extractRenderState(g, mouseX, mouseY, delta);
		// Подпись поверх всех окон: по центру сверху, узкая и не мешает обзору.
		// Нижний край плашки — ровно y=16, чтобы не задевать рамки первого ряда панелей.
		Font font = Minecraft.getInstance().font;
		int textW = font.width(BRAND);
		int bx = (width - textW) / 2;
		g.fill(bx - 5, 1, bx + textW + 5, font.lineHeight + 5, 0xa60c0808);
		g.fill(bx - 5, 1, bx + textW + 5, 2, COL_FRAME);
		g.text(font, BRAND, bx, 3, COL_TEXT_ON);
	}

	/**
	 * Плавный выезд: каждое окно догоняет целевое смещение по X, рассчитанное
	 * из времени с момента открытия (easeOut — быстрый старт, мягкая посадка).
	 */
	private void animate() {
		if (!animating) {
			return;
		}
		double elapsed = (System.nanoTime() - openTime) / 1_000_000_000.0;
		boolean finished = true;
		for (int i = 0; i < panels.size(); i++) {
			Panel p = panels.get(i);
			double t = (elapsed - i * ANIM_STAGGER) / ANIM_DURATION;
			if (t < 0) {
				t = 0;
			}
			if (t < 1) {
				finished = false;
			} else {
				t = 1;
			}
			double eased = 1.0 - Math.pow(1.0 - t, 3.0);
			int target = (int) Math.round(-ANIM_SLIDE * (1.0 - eased));
			int dx = target - p.appliedOffset;
			if (dx != 0) {
				p.moveBy(dx, 0);
				p.appliedOffset = target;
			}
		}
		if (finished) {
			animating = false;
		}
	}

	/** Обрезает строку под ширину, добавляя многоточие. */
	private static String clip(Font font, String text, int maxWidth) {
		if (maxWidth <= 0) {
			return "";
		}
		if (font.width(text) <= maxWidth) {
			return text;
		}
		String ellipsis = "...";
		int limit = maxWidth - font.width(ellipsis);
		int end = text.length();
		while (end > 0 && font.width(text.substring(0, end)) > limit) {
			end--;
		}
		return text.substring(0, end) + ellipsis;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double lastX, double lastY) {
		for (Panel p : panels) {
			if (!p.dragging) {
				continue;
			}
			int dx = (int) Math.round(event.x() - p.lastX);
			int dy = (int) Math.round(event.y() - p.lastY);
			if (dx != 0 || dy != 0) {
				p.moveBy(dx, dy);
				p.lastX = event.x();
				p.lastY = event.y();
			}
			return true;
		}
		return super.mouseDragged(event, lastX, lastY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		boolean was = false;
		for (Panel p : panels) {
			was |= p.dragging;
			p.dragging = false;
		}
		return was || super.mouseReleased(event);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return true;
	}

	/** Одиночная игра не должна ставиться на паузу из-за меню. */
	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
