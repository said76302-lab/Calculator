package com.example.skaiiuokl;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private CalculatorEngine engine;

    private TextView tvExpression;
    private TextView tvDisplay;
    private ConstraintLayout historyPanel;
    private TextView tvEmptyHistory;
    private RecyclerView rvHistory;
    private HistoryAdapter historyAdapter;

    private Button btnMC;
    private Button btnMR;
    private Button btnMPlus;
    private Button btnMMinus;
    private Button btnMS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (historyPanel.getVisibility() == View.VISIBLE) {
                    historyPanel.setVisibility(View.GONE);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        initViews();
        initEngine();
        initHistory();
        setupKeypadListeners();

        if (savedInstanceState != null) {
            CalculatorEngine.State state = (CalculatorEngine.State) savedInstanceState.getSerializable("engine_state");
            if (state != null) {
                engine.restoreState(state);
            }
            boolean historyVisible = savedInstanceState.getBoolean("history_visible", false);
            if (historyVisible) {
                updateHistoryView();
                historyPanel.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("engine_state", engine.saveState());
        outState.putBoolean("history_visible", historyPanel.getVisibility() == View.VISIBLE);
    }

    private void initViews() {
        tvExpression = findViewById(R.id.tvExpression);
        tvDisplay = findViewById(R.id.tvDisplay);
        historyPanel = findViewById(R.id.historyPanel);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        rvHistory = findViewById(R.id.rvHistory);

        btnMC = findViewById(R.id.btnMC);
        btnMR = findViewById(R.id.btnMR);
        btnMPlus = findViewById(R.id.btnMPlus);
        btnMMinus = findViewById(R.id.btnMMinus);
        btnMS = findViewById(R.id.btnMS);
    }

    private void initEngine() {
        engine = new CalculatorEngine();
        engine.setListener((display, expression, isError) -> {
            tvDisplay.setText(display);
            tvExpression.setText(expression);
            updateMemoryButtonsUI();
        });
        updateMemoryButtonsUI();
    }

    private void updateMemoryButtonsUI() {
        if (engine == null) return;
        boolean hasMem = engine.hasMemory();
        if (btnMC != null) {
            btnMC.setEnabled(hasMem);
            btnMC.setAlpha(hasMem ? 1.0f : 0.4f);
        }
        if (btnMR != null) {
            btnMR.setEnabled(hasMem);
            btnMR.setAlpha(hasMem ? 1.0f : 0.4f);
        }
    }

    private void initHistory() {
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new HistoryAdapter(item -> {
            engine.restoreFromHistory(item);
            historyPanel.setVisibility(View.GONE);
        });
        rvHistory.setAdapter(historyAdapter);

        ImageButton btnHistoryToggle = findViewById(R.id.btnHistoryToggle);
        btnHistoryToggle.setOnClickListener(v -> toggleHistoryPanel());

        ImageButton btnClearHistory = findViewById(R.id.btnClearHistory);
        btnClearHistory.setOnClickListener(v -> {
            engine.clearHistory();
            updateHistoryView();
        });
    }

    private void toggleHistoryPanel() {
        if (historyPanel.getVisibility() == View.VISIBLE) {
            historyPanel.setVisibility(View.GONE);
        } else {
            updateHistoryView();
            historyPanel.setVisibility(View.VISIBLE);
        }
    }

    private void updateHistoryView() {
        if (engine.getHistoryList().isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
            historyAdapter.setItems(engine.getHistoryList());
        }
    }

    private void setupKeypadListeners() {
        // Digits
        int[] digitButtonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        for (int id : digitButtonIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                char digit = ((Button) v).getText().charAt(0);
                engine.inputDigit(digit);
            });
        }

        // Decimal point
        findViewById(R.id.btnDecimal).setOnClickListener(v -> engine.inputDecimal());

        // Backspace
        findViewById(R.id.btnBackspace).setOnClickListener(v -> engine.inputBackspace());

        // Clear Entry (CE)
        findViewById(R.id.btnClearEntry).setOnClickListener(v -> engine.clearEntry());

        // Clear (C)
        findViewById(R.id.btnClear).setOnClickListener(v -> engine.clear());

        // Sign toggle (+/-)
        findViewById(R.id.btnNegate).setOnClickListener(v -> engine.negate());

        // Binary operators
        findViewById(R.id.btnAdd).setOnClickListener(v ->
                engine.performBinaryOperator(CalculatorEngine.Operator.ADD, getString(R.string.error_divide_zero)));
        findViewById(R.id.btnSubtract).setOnClickListener(v ->
                engine.performBinaryOperator(CalculatorEngine.Operator.SUBTRACT, getString(R.string.error_divide_zero)));
        findViewById(R.id.btnMultiply).setOnClickListener(v ->
                engine.performBinaryOperator(CalculatorEngine.Operator.MULTIPLY, getString(R.string.error_divide_zero)));
        findViewById(R.id.btnDivide).setOnClickListener(v ->
                engine.performBinaryOperator(CalculatorEngine.Operator.DIVIDE, getString(R.string.error_divide_zero)));

        // Unary operators
        findViewById(R.id.btnPercent).setOnClickListener(v -> engine.performPercent());
        findViewById(R.id.btnSquare).setOnClickListener(v -> engine.performSquare());
        findViewById(R.id.btnSqrt).setOnClickListener(v ->
                engine.performSquareRoot(getString(R.string.error_invalid_input)));
        findViewById(R.id.btnReciprocal).setOnClickListener(v ->
                engine.performReciprocal(getString(R.string.error_divide_zero)));

        // Equals
        findViewById(R.id.btnEquals).setOnClickListener(v ->
                engine.calculateEquals(getString(R.string.error_divide_zero)));

        // Memory buttons
        if (btnMC != null) btnMC.setOnClickListener(v -> engine.memoryClear());
        if (btnMR != null) btnMR.setOnClickListener(v -> engine.memoryRecall());
        if (btnMPlus != null) btnMPlus.setOnClickListener(v -> engine.memoryAdd());
        if (btnMMinus != null) btnMMinus.setOnClickListener(v -> engine.memorySubtract());
        if (btnMS != null) btnMS.setOnClickListener(v -> engine.memoryStore());
    }
}