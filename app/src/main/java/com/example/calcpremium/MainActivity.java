package com.example.calcpremium;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;

    private StringBuilder expression = new StringBuilder();

    private boolean resultShown = false;
    private boolean errorShown = false;

    private static final int MAX_LENGTH = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        // Set premium button appearance and labels
        setupAllButtons();

        // Set button functionality
        setupNumberButtons();
        setupOperatorButtons();
        setupActionButtons();

        updateDisplay();
    }

    // =========================================
    // PREMIUM BUTTON DESIGN AND LABELS
    // =========================================

    private void setupAllButtons() {

        int[] ids = {
                R.id.btnClear,
                R.id.btnBackspace,
                R.id.btnPercent,
                R.id.btnDivide,
                R.id.btn7,
                R.id.btn8,
                R.id.btn9,
                R.id.btnMultiply,
                R.id.btn4,
                R.id.btn5,
                R.id.btn6,
                R.id.btnMinus,
                R.id.btn1,
                R.id.btn2,
                R.id.btn3,
                R.id.btnPlus,
                R.id.btnSign,
                R.id.btn0,
                R.id.btnDecimal,
                R.id.btnEquals
        };

        String[] labels = {
                "AC", "⌫", "%", "÷",
                "7", "8", "9", "×",
                "4", "5", "6", "−",
                "1", "2", "3", "+",
                "±", "0", ".", "="
        };

        for (int i = 0; i < ids.length; i++) {

            Button button = findViewById(ids[i]);

            if (button == null) {
                continue;
            }

            button.setText(labels[i]);
            button.setTextSize(22);
            button.setTypeface(Typeface.DEFAULT_BOLD);
            button.setAllCaps(false);
            button.setGravity(android.view.Gravity.CENTER);
            button.setTextColor(Color.WHITE);

            button.setBackgroundTintList(null);
            button.setStateListAnimator(null);
            button.setPadding(0, 0, 0, 0);

            int backgroundColor;

            if (i == 0 || i == 1 || i == 16) {
                backgroundColor = Color.rgb(48, 43, 69);
            } else if (i == 19) {
                backgroundColor = Color.rgb(139, 101, 240);
            } else if (
                    i == 2 || i == 3 ||
                            i == 7 || i == 11 || i == 15
            ) {
                backgroundColor = Color.rgb(100, 68, 165);
            } else {
                backgroundColor = Color.rgb(40, 38, 61);
            }

            GradientDrawable background = new GradientDrawable();
            background.setColor(backgroundColor);
            background.setCornerRadius(dp(18));

            if (i == 0) {
                button.setTextColor(Color.rgb(255, 130, 149));
            }

            if (i == 19) {
                background.setStroke(dp(1), Color.rgb(194, 165, 255));
            } else {
                background.setStroke(dp(1), Color.rgb(60, 55, 82));
            }

            button.setBackground(background);
            button.setVisibility(View.VISIBLE);
            button.setEnabled(true);
        }
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    // =========================================
    // NUMBER BUTTONS
    // =========================================

    private void setupNumberButtons() {

        int[] ids = {
                R.id.btn0, R.id.btn1,
                R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7,
                R.id.btn8, R.id.btn9
        };

        for (int i = 0; i < ids.length; i++) {

            final String number = String.valueOf(i);

            Button button = findViewById(ids[i]);

            button.setOnClickListener(v -> appendNumber(number));
        }

        findViewById(R.id.btnDecimal)
                .setOnClickListener(v -> appendDecimal());
    }

    // =========================================
    // OPERATOR BUTTONS
    // =========================================

    private void setupOperatorButtons() {

        findViewById(R.id.btnPlus)
                .setOnClickListener(v -> appendOperator('+'));

        findViewById(R.id.btnMinus)
                .setOnClickListener(v -> appendOperator('-'));

        findViewById(R.id.btnMultiply)
                .setOnClickListener(v -> appendOperator('*'));

        findViewById(R.id.btnDivide)
                .setOnClickListener(v -> appendOperator('/'));
    }

    // =========================================
    // ACTION BUTTONS
    // =========================================

    private void setupActionButtons() {

        findViewById(R.id.btnClear)
                .setOnClickListener(v -> clearAll());

        findViewById(R.id.btnBackspace)
                .setOnClickListener(v -> backspace());

        findViewById(R.id.btnEquals)
                .setOnClickListener(v -> calculateResult());

        findViewById(R.id.btnPercent)
                .setOnClickListener(v -> applyPercentage());

        findViewById(R.id.btnSign)
                .setOnClickListener(v -> toggleSign());
    }

    // =========================================
    // PREPARE INPUT
    // =========================================

    private void prepareNewInput() {

        if (errorShown) {
            clearAll();
        }

        if (resultShown) {
            expression.setLength(0);
            resultShown = false;
            tvExpression.setText("");
        }
    }

    // =========================================
    // ADD NUMBER
    // =========================================

    private void appendNumber(String number) {

        prepareNewInput();

        if (expression.length() >= MAX_LENGTH) return;

        String current = getCurrentNumber();

        if (current.equals("0")) {

            int start = getCurrentNumberStart();

            expression.replace(start, expression.length(), number);

        } else if (current.equals("-0")) {

            int start = getCurrentNumberStart();

            expression.replace(start, expression.length(), "-" + number);

        } else {

            expression.append(number);
        }

        updateDisplay();
    }

    // =========================================
    // DECIMAL
    // =========================================

    private void appendDecimal() {

        prepareNewInput();

        if (expression.length() >= MAX_LENGTH) return;

        String current = getCurrentNumber();

        if (current.contains(".")) return;

        if (current.isEmpty() || current.equals("-")) {
            expression.append("0.");
        } else {
            expression.append(".");
        }

        updateDisplay();
    }

    // =========================================
    // OPERATORS
    // =========================================

    private void appendOperator(char operator) {

        if (errorShown) {
            clearAll();
        }

        if (expression.length() == 0) {

            if (operator == '-') {
                expression.append('-');
                updateDisplay();
            }

            return;
        }

        if (resultShown) {
            resultShown = false;
            tvExpression.setText("");
        }

        char last = expression.charAt(expression.length() - 1);

        if (last == '.') return;

        if (isOperator(last)) {

            if (operator == '-' && last != '-') {

                if (expression.length() < MAX_LENGTH) {
                    expression.append('-');
                }

            } else if (
                    last == '-' &&
                            expression.length() >= 2 &&
                            isOperator(expression.charAt(expression.length() - 2))
            ) {

                expression.deleteCharAt(expression.length() - 1);

                if (operator != '-') {
                    expression.setCharAt(
                            expression.length() - 1, operator
                    );
                }

            } else {

                expression.setCharAt(expression.length() - 1, operator);
            }

        } else {

            if (expression.length() < MAX_LENGTH) {
                expression.append(operator);
            }
        }

        updateDisplay();
    }

    // =========================================
    // CLEAR
    // =========================================

    private void clearAll() {

        expression.setLength(0);

        resultShown = false;
        errorShown = false;

        tvExpression.setText("");
        tvResult.setText("0");
    }

    // =========================================
    // BACKSPACE
    // =========================================

    private void backspace() {

        if (errorShown) {
            clearAll();
            return;
        }

        if (resultShown) {
            resultShown = false;
            tvExpression.setText("");
        }

        if (expression.length() > 0) {
            expression.deleteCharAt(expression.length() - 1);
        }

        updateDisplay();
    }

    // =========================================
    // PERCENTAGE
    // =========================================

    private void applyPercentage() {

        prepareNewInput();

        if (expression.length() == 0) return;

        String current = getCurrentNumber();

        if (current.isEmpty() || current.equals("-")) return;

        try {

            double value = Double.parseDouble(current);

            String formatted = formatResult(value / 100.0);

            int start = getCurrentNumberStart();

            expression.replace(start, expression.length(), formatted);

            updateDisplay();

        } catch (Exception e) {
            showError();
        }
    }

    // =========================================
    // PLUS MINUS
    // =========================================

    private void toggleSign() {

        prepareNewInput();

        if (expression.length() == 0) {
            expression.append('-');
            updateDisplay();
            return;
        }

        String current = getCurrentNumber();

        if (current.isEmpty() || current.equals("-")) return;

        int start = getCurrentNumberStart();

        if (current.startsWith("-")) {
            expression.deleteCharAt(start);
        } else if (expression.length() < MAX_LENGTH) {
            expression.insert(start, '-');
        }

        updateDisplay();
    }

    // =========================================
    // CURRENT NUMBER
    // =========================================

    private int getCurrentNumberStart() {

        int start = expression.length();

        while (start > 0) {

            char c = expression.charAt(start - 1);

            if (Character.isDigit(c) || c == '.') {
                start--;
            } else {
                break;
            }
        }

        if (start > 0 &&
                expression.charAt(start - 1) == '-') {

            if (start - 1 == 0 ||
                    isOperator(expression.charAt(start - 2))) {
                start--;
            }
        }

        return start;
    }

    private String getCurrentNumber() {
        return expression.substring(getCurrentNumberStart());
    }

    // =========================================
    // CALCULATE
    // =========================================

    private void calculateResult() {

        if (expression.length() == 0) return;

        try {

            String input = expression.toString();

            double result = new ExpressionParser(input).parse();

            String formatted = formatResult(result);

            tvExpression.setText(
                    input.replace("*", "×")
                            .replace("/", "÷")
                            .replace("-", "−")
            );

            tvResult.setText(formatted);

            expression.setLength(0);
            expression.append(formatted);

            resultShown = true;
            errorShown = false;

        } catch (Exception e) {
            showError();
        }
    }

    // =========================================
    // FORMAT RESULT
    // =========================================

    private String formatResult(double value) {

        if (!Double.isFinite(value)) {
            throw new ArithmeticException("Invalid result");
        }

        if (Math.abs(value) < 1e-12) {
            value = 0;
        }

        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString();
    }

    // =========================================
    // UPDATE DISPLAY
    // =========================================

    private void updateDisplay() {

        String display = expression.toString()
                .replace("*", "×")
                .replace("/", "÷")
                .replace("-", "−");

        tvExpression.setText(display);

        if (expression.length() == 0) {
            tvResult.setText("0");
        } else {
            tvResult.setText(display);
        }
    }

    // =========================================
    // ERROR
    // =========================================

    private void showError() {

        expression.setLength(0);

        tvExpression.setText("Invalid calculation");
        tvResult.setText("Error");

        resultShown = false;
        errorShown = true;
    }

    // =========================================
    // OPERATOR CHECK
    // =========================================

    private boolean isOperator(char c) {

        return c == '+' || c == '-' ||
                c == '*' || c == '/';
    }

    // =========================================
    // EXPRESSION PARSER - BODMAS
    // =========================================

    private static class ExpressionParser {

        private final String input;
        private int position = 0;

        ExpressionParser(String input) {
            this.input = input;
        }

        double parse() {

            double result = parseExpression();

            if (position != input.length()) {
                throw new IllegalArgumentException("Invalid expression");
            }

            if (!Double.isFinite(result)) {
                throw new ArithmeticException("Invalid result");
            }

            return result;
        }

        private double parseExpression() {

            double value = parseTerm();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator == '+') {
                    position++;
                    value += parseTerm();

                } else if (operator == '-') {
                    position++;
                    value -= parseTerm();

                } else {
                    break;
                }
            }

            return value;
        }

        private double parseTerm() {

            double value = parseFactor();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator == '*') {
                    position++;
                    value *= parseFactor();

                } else if (operator == '/') {

                    position++;

                    double divisor = parseFactor();

                    if (divisor == 0.0) {
                        throw new ArithmeticException("Division by zero");
                    }

                    value /= divisor;

                } else {
                    break;
                }
            }

            return value;
        }

        private double parseFactor() {

            if (position < input.length()) {

                char c = input.charAt(position);

                if (c == '+') {
                    position++;
                    return parseFactor();
                }

                if (c == '-') {
                    position++;
                    return -parseFactor();
                }
            }

            return parseNumber();
        }

        private double parseNumber() {

            int start = position;

            boolean hasDigit = false;
            boolean hasDecimal = false;

            while (position < input.length()) {

                char c = input.charAt(position);

                if (Character.isDigit(c)) {
                    hasDigit = true;
                    position++;

                } else if (c == '.' && !hasDecimal) {
                    hasDecimal = true;
                    position++;

                } else {
                    break;
                }
            }

            if (!hasDigit) {
                throw new IllegalArgumentException("Invalid number");
            }

            return Double.parseDouble(
                    input.substring(start, position)
            );
        }
    }
}
