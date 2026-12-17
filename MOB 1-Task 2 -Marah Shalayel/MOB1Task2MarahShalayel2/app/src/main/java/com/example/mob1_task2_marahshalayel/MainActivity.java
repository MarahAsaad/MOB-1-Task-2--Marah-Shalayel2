package com.example.mob1_task2_marahshalayel;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private View sectionDice, sectionLemon, sectionTip, recyclerAffirmations, recyclerCourses;
    private ImageView diceImage, imageLemonState;
    private TextView textAction, tipResultTextView;
    private TextInputEditText costEditText, tipPercentageEditText;
    private SwitchMaterial roundUpSwitch;

    private final Random random = new Random();
    private String lemonadeState = "SELECT";
    private int squeezeCount = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sectionDice = findViewById(R.id.section_dice);
        sectionLemon = findViewById(R.id.section_lemon);
        sectionTip = findViewById(R.id.section_tip);
        recyclerAffirmations = findViewById(R.id.recycler_affirmations);
        recyclerCourses = findViewById(R.id.recycler_courses);

        findViewById(R.id.btn_tab_dice).setOnClickListener(v -> showSection(sectionDice));
        findViewById(R.id.btn_tab_lemon).setOnClickListener(v -> showSection(sectionLemon));
        findViewById(R.id.btn_tab_tip).setOnClickListener(v -> showSection(sectionTip));
        findViewById(R.id.btn_tab_affirm).setOnClickListener(v -> showSection(recyclerAffirmations));
        findViewById(R.id.btn_tab_courses).setOnClickListener(v -> showSection(recyclerCourses));

        setupDice();
        setupLemonade();
        setupTipCalculator();
        setupAffirmations();
        setupCourses();
    }

    private void showSection(View target) {
        sectionDice.setVisibility(View.GONE);
        sectionLemon.setVisibility(View.GONE);
        sectionTip.setVisibility(View.GONE);
        recyclerAffirmations.setVisibility(View.GONE);
        recyclerCourses.setVisibility(View.GONE);
        target.setVisibility(View.VISIBLE);
    }

    private void setupDice() {
        diceImage = findViewById(R.id.dice_image);
        Button rollButton = findViewById(R.id.roll_button);
        rollButton.setOnClickListener(v -> rollDice());
        rollDice();
    }

    private void rollDice() {
        int roll = random.nextInt(6) + 1;
        int resId;
        switch (roll) {
            case 1: resId = R.drawable.dice_1; break;
            case 2: resId = R.drawable.dice_2; break;
            case 3: resId = R.drawable.dice_3; break;
            case 4: resId = R.drawable.dice_4; break;
            case 5: resId = R.drawable.dice_5; break;
            default: resId = R.drawable.dice_6; break;
        }
        diceImage.setImageResource(resId);
    }

    private void setupLemonade() {
        textAction = findViewById(R.id.text_action);
        imageLemonState = findViewById(R.id.image_lemon_state);
        imageLemonState.setOnClickListener(v -> clickLemonImage());
        updateLemonUi();
    }

    private void clickLemonImage() {
        switch (lemonadeState) {
            case "SELECT":
                lemonadeState = "SQUEEZE";
                squeezeCount = random.nextInt(4) + 2;
                break;
            case "SQUEEZE":
                squeezeCount--;
                if (squeezeCount == 0) lemonadeState = "DRINK";
                break;
            case "DRINK":
                lemonadeState = "RESTART";
                break;
            case "RESTART":
                lemonadeState = "SELECT";
                break;
        }
        updateLemonUi();
    }

    private void updateLemonUi() {
        switch (lemonadeState) {
            case "SELECT":
                textAction.setText(R.string.lemon_select);
                imageLemonState.setImageResource(R.drawable.lemon_tree);
                break;
            case "SQUEEZE":
                textAction.setText(R.string.lemon_squeeze);
                imageLemonState.setImageResource(R.drawable.lemon_squeeze);
                break;
            case "DRINK":
                textAction.setText(R.string.lemon_drink);
                imageLemonState.setImageResource(R.drawable.lemon_drink);
                break;
            case "RESTART":
                textAction.setText(R.string.lemon_restart);
                imageLemonState.setImageResource(R.drawable.lemon_restart);
                break;
        }
    }

    private void setupTipCalculator() {
        costEditText = findViewById(R.id.cost_of_service_edit_text);
        tipPercentageEditText = findViewById(R.id.tip_percentage_edit_text);
        roundUpSwitch = findViewById(R.id.round_up_switch);
        tipResultTextView = findViewById(R.id.tip_result);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { calculateTip(); }
            @Override public void afterTextChanged(Editable s) {}
        };
        costEditText.addTextChangedListener(watcher);
        tipPercentageEditText.addTextChangedListener(watcher);
        roundUpSwitch.setOnCheckedChangeListener((b, isChecked) -> calculateTip());
        calculateTip();
    }

    private void calculateTip() {
        String costStr = costEditText.getText() != null ? costEditText.getText().toString().trim() : "";
        String tipStr = tipPercentageEditText.getText() != null ? tipPercentageEditText.getText().toString().trim() : "";
        if (costStr.isEmpty()) {
            tipResultTextView.setText(getString(R.string.tip_amount, NumberFormat.getCurrencyInstance().format(0)));
            return;
        }
        double cost = Double.parseDouble(costStr);
        double pct = tipStr.isEmpty() ? 0.0 : Double.parseDouble(tipStr);
        double tip = (pct / 100.0) * cost;
        if (roundUpSwitch.isChecked()) tip = Math.ceil(tip);
        tipResultTextView.setText(getString(R.string.tip_amount, NumberFormat.getCurrencyInstance().format(tip)));
    }

    private void setupAffirmations() {
        RecyclerView rv = (RecyclerView) recyclerAffirmations;
        rv.setLayoutManager(new LinearLayoutManager(this));
        List<int[]> items = Arrays.asList(
                new int[]{R.string.affirmation1, R.drawable.affirmation_one},
                new int[]{R.string.affirmation2, R.drawable.affirmation_two},
                new int[]{R.string.affirmation3, R.drawable.affirmation_three}
        );
        rv.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_affirmation, parent, false);
                return new RecyclerView.ViewHolder(v) {};
            }
            @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                ((TextView) holder.itemView.findViewById(R.id.item_title)).setText(items.get(position)[0]);
                ((ImageView) holder.itemView.findViewById(R.id.item_image)).setImageResource(items.get(position)[1]);
            }
            @Override public int getItemCount() { return items.size(); }
        });
    }

    private void setupCourses() {
        RecyclerView rv = (RecyclerView) recyclerCourses;
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        Object[][] courses = {
                {R.string.topic_android, 24, R.drawable.course_android},
                {R.string.topic_design, 18, R.drawable.course_design},
                {R.string.topic_android, 30, R.drawable.course_android},
                {R.string.topic_design, 15, R.drawable.course_design}
        };
        rv.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.grid_item_course, parent, false);
                return new RecyclerView.ViewHolder(v) {};
            }
            @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                ((TextView) holder.itemView.findViewById(R.id.course_title)).setText((int) courses[position][0]);
                ((TextView) holder.itemView.findViewById(R.id.course_lessons_count))
                        .setText(getString(R.string.lessons_count, (int) courses[position][1]));
                ((ImageView) holder.itemView.findViewById(R.id.course_image)).setImageResource((int) courses[position][2]);
            }
            @Override public int getItemCount() { return courses.length; }
        });
    }
}