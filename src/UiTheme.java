import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Shared look and feel helpers for every screen of the visualizer.
 * Keeping the styling in one place makes all frames feel like one app.
 */
public final class UiTheme {

    // Core palette used across the application.
    public static final Color BACKGROUND = new Color(238, 243, 246);
    public static final Color TITLE_COLOR = new Color(32, 56, 68);
    public static final Color TEXT_COLOR = new Color(48, 62, 72);
    public static final Color MUTED_TEXT = new Color(108, 123, 133);
    public static final Color BORDER_COLOR = new Color(198, 210, 218);

    // Buttons keep the section color, while Back/Clear stay visually distinct.
    public static final Color BACK_COLOR = new Color(104, 116, 128);
    public static final Color CLEAR_COLOR = new Color(176, 98, 98);
    public static final Color EXIT_COLOR = new Color(84, 94, 104);

    public static final String FONT_FAMILY = "Segoe UI";

    private UiTheme() {
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    /** Applies application-wide defaults before any window is created. */
    public static void installGlobalDefaults() {
        UIManager.put("Label.font", font(Font.PLAIN, 14));
        UIManager.put("Button.font", font(Font.BOLD, 15));
        UIManager.put("TextField.font", font(Font.PLAIN, 14));
        UIManager.put("TextArea.font", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 14));
        UIManager.put("ToolTip.font", font(Font.PLAIN, 13));
        UIManager.put("TitledBorder.font", font(Font.BOLD, 12));
        UIManager.put("ScrollBar.width", 12);
    }

    /** Styles one button, including Back/Clear/Exit variants. */
    public static void styleButton(JButton button, Color accent) {
        String text = button.getText() == null ? "" : button.getText();
        Color base = accent;

        if (text.equalsIgnoreCase("back")) {
            base = BACK_COLOR;
            button.setText("\u2190 Back");
            if (button.getToolTipText() == null) {
                button.setToolTipText("Go back to the previous screen (Esc)");
            }
        } else if (text.equalsIgnoreCase("exit")) {
            base = EXIT_COLOR;
            if (button.getToolTipText() == null) {
                button.setToolTipText("Close the application");
            }
        } else if (text.equalsIgnoreCase("clear")) {
            base = CLEAR_COLOR;
            if (button.getToolTipText() == null) {
                button.setToolTipText("Remove all data from this structure");
            }
        }

        button.setUI(new RoundedButtonUI());
        button.setBackground(base);
        button.setForeground(Color.WHITE);
        button.setFont(font(Font.BOLD, 15));
        button.setFocusPainted(false);
        button.setFocusable(true);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(new EmptyBorder(6, 14, 6, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setRolloverEnabled(true);
    }

    /**
     * Recursively styles all controls inside a screen and configures the frame
     * itself (Escape shortcut, Enter shortcut, initial focus).
     */
    public static void styleContainer(Container container, Color accent) {
        Component[] components = container.getComponents();

        for (Component component : components) {
            if (component instanceof JButton) {
                styleButton((JButton) component, accent);
            } else if (component instanceof JTextField) {
                styleTextField((JTextField) component, accent);
            } else if (component instanceof JTextArea) {
                styleTextArea((JTextArea) component);
            } else if (component instanceof JScrollPane) {
                styleScrollPane((JScrollPane) component);
            } else if (component instanceof JLabel) {
                styleLabel((JLabel) component);
            }

            if (component instanceof Container) {
                styleContainer((Container) component, accent);
            }
        }

        if (container instanceof JFrame) {
            configureFrame((JFrame) container, accent);
        }
    }

    public static void styleTextField(JTextField field, Color accent) {
        field.setFont(font(Font.PLAIN, 14));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(TEXT_COLOR);
        field.setMargin(new Insets(0, 2, 0, 2));
        field.setBorder(fieldBorder(BORDER_COLOR));

        // Highlight the border of the field that currently has focus.
        for (java.awt.event.FocusListener listener : field.getFocusListeners()) {
            field.removeFocusListener(listener);
        }
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(accent));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(BORDER_COLOR));
            }
        });
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(font(Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setForeground(TEXT_COLOR);
        area.setCaretColor(TEXT_COLOR);
        area.setBorder(new EmptyBorder(8, 6, 4, 6));
        area.setSelectionColor(new Color(210, 228, 236));

        // Keep the newest log line visible after every operation.
        area.getDocument().addDocumentListener(new DocumentListener() {
            private void scrollToEnd() {
                SwingUtilities.invokeLater(
                        () -> area.setCaretPosition(area.getDocument().getLength()));
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                scrollToEnd();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                scrollToEnd();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                scrollToEnd();
            }
        });
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        if (scrollPane.getViewport().getView() instanceof JTextArea) {
            TitledBorder title = BorderFactory.createTitledBorder(
                    new LineBorder(BORDER_COLOR, 1, true),
                    "Operation Log",
                    TitledBorder.LEFT,
                    TitledBorder.TOP,
                    font(Font.BOLD, 12),
                    TEXT_COLOR);
            title.setTitleJustification(TitledBorder.LEFT);
            scrollPane.setBorder(title);
        } else {
            scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        }

        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(18);
    }

    public static void styleLabel(JLabel label) {
        Font current = label.getFont();
        int size = current == null ? 14 : current.getSize();
        int style = current == null ? Font.PLAIN : current.getStyle();

        if (size >= 20) {
            label.setForeground(TITLE_COLOR);
            label.setFont(font(Font.BOLD, size));
        } else if (size <= 14) {
            label.setForeground(TEXT_COLOR);
            label.setFont(font(style, 14));
        }
    }

    /** Adds window-level behavior such as Esc/Enter shortcuts and focus. */
    public static void configureFrame(JFrame frame, Color accent) {
        frame.getContentPane().setBackground(BACKGROUND);

        if (frame.getTitle() == null || frame.getTitle().trim().isEmpty()) {
            frame.setTitle(friendlyTitle(frame.getClass().getSimpleName()));
        }

        JButton back = findButton(frame, true);
        JTextField field = findTextField(frame);

        if (back != null) {
            KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
            frame.getRootPane().registerKeyboardAction(
                    (ActionEvent e) -> {
                        if (back.isShowing() && back.isEnabled()) {
                            back.doClick();
                        }
                    },
                    escape,
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
        }

        if (field != null) {
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    field.requestFocusInWindow();
                }
            });

            // Enter runs the main operation of the screen (Insert, Push, Enqueue...).
            JButton primary = findPrimaryButton(frame);
            if (primary != null) {
                frame.getRootPane().setDefaultButton(primary);
            }
        }
    }

    private static Border fieldBorder(Color color) {
        return new CompoundBorder(
                new LineBorder(color, 1, true),
                new EmptyBorder(1, 6, 1, 6));
    }

    /** Converts a class name such as AVLTreeVisualizer into a window title. */
    private static String friendlyTitle(String className) {
        String title = className.replaceAll("([A-Z]+)([A-Z][a-z])", "$1 $2");
        title = title.replaceAll("([a-z0-9])([A-Z])", "$1 $2");
        title = title.replace(" To ", " to ");
        return title.replace("Two Way", "Two-Way");
    }

    private static JButton findButton(Container container, boolean backButton) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton) {
                String text = ((JButton) component).getText();
                boolean isBack = "Back".equals(text) || "\u2190 Back".equals(text);
                if (isBack == backButton) {
                    return (JButton) component;
                }
            }
            if (component instanceof Container) {
                JButton found = findButton((Container) component, backButton);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JTextField findTextField(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JTextField) {
                return (JTextField) component;
            }
            if (component instanceof Container) {
                JTextField found = findTextField((Container) component);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JButton findPrimaryButton(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;
                String text = button.getText();
                if (text == null) {
                    continue;
                }
                boolean skip = text.equals("Back")
                        || text.equals("\u2190 Back")
                        || text.equalsIgnoreCase("Clear")
                        || text.equalsIgnoreCase("Exit");
                if (!skip) {
                    return button;
                }
            }
            if (component instanceof Container) {
                JButton found = findPrimaryButton((Container) component);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** A simple rounded button with hover and pressed feedback. */
    private static final class RoundedButtonUI extends BasicButtonUI {

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton button = (AbstractButton) c;
            ButtonModel model = button.getModel();
            Color base = button.getBackground();

            Color fill;
            if (!button.isEnabled()) {
                fill = mix(base, Color.GRAY, 0.45f);
            } else if (model.isPressed() || model.isArmed()) {
                fill = mix(base, Color.BLACK, 0.18f);
            } else if (model.isRollover()) {
                fill = mix(base, Color.WHITE, 0.16f);
            } else {
                fill = base;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = c.getWidth() - 1;
            int height = c.getHeight() - 1;
            int arc = Math.min(20, height);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, width, height, arc, arc);

            g2.setColor(new Color(255, 255, 255, 80));
            g2.drawRoundRect(0, 0, width, height, arc, arc);

            if (button.isFocusOwner()) {
                g2.setColor(new Color(255, 255, 255, 190));
                g2.drawRoundRect(2, 2, width - 4, height - 4, arc - 4, arc - 4);
            }

            g2.dispose();
            super.paint(g, c);
        }
    }

    /** Slim, modern scrollbars without the dated arrow buttons. */
    private static final class SlimScrollBarUI extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(168, 182, 192);
            trackColor = new Color(246, 248, 250);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return invisibleButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return invisibleButton();
        }

        private JButton invisibleButton() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            button.setFocusable(false);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(trackColor);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(
                    thumbBounds.x + 3,
                    thumbBounds.y + 2,
                    thumbBounds.width - 6,
                    thumbBounds.height - 4,
                    8,
                    8);
            g2.dispose();
        }

        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(8, 28);
        }
    }

    private static Color mix(Color first, Color second, float amount) {
        int red = (int) (first.getRed() + (second.getRed() - first.getRed()) * amount);
        int green = (int) (first.getGreen() + (second.getGreen() - first.getGreen()) * amount);
        int blue = (int) (first.getBlue() + (second.getBlue() - first.getBlue()) * amount);
        return new Color(clamp(red), clamp(green), clamp(blue));
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
