package ru.kusova.droidquest;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    // ==================== ШАГ 10.1 ====================
    // ДОБАВЛЕНО: константа для кода запроса (нужна для startActivityForResult)
    private static final int REQUEST_CODE_DECEIT = 0;

    // Поля для виджетов
    private TextView mQuestionTextView;
    private Button mTrueButton;
    private Button mFalseButton;
    private ImageButton mPrevButton;      // ← ИЗМЕНЕНО: Button → ImageButton
    private ImageButton mNextButton;      // ← ИЗМЕНЕНО: Button → ImageButton
    private Button mDeceitButton;

    // ==================== ШАГ 10.3 ====================
    // ДОБАВЛЕНО: флаг, подсмотрел ли пользователь ответ
    private boolean mIsDeceiver;

    // Массив вопросов
    private Question[] mQuestionBank = new Question[] {
            new Question(R.string.question_1, true),
            new Question(R.string.question_2, false),
            new Question(R.string.question_3, true),
            new Question(R.string.question_4, true),
            new Question(R.string.question_5, false),
            new Question(R.string.question_6, false),
            new Question(R.string.question_7, true),
            new Question(R.string.question_8, true),
            new Question(R.string.question_9, true),
            new Question(R.string.question_10, false)
    };

    private int mCurrentIndex = 0;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Получаем ссылки на виджеты
        mQuestionTextView = findViewById(R.id.question_text_view);
        mTrueButton = findViewById(R.id.true_button);
        mFalseButton = findViewById(R.id.false_button);
        mPrevButton = findViewById(R.id.prev_button);    // Теперь работает
        mNextButton = findViewById(R.id.next_button);    // Теперь работает
        mDeceitButton = findViewById(R.id.deceit_button);

        // Устанавливаем первый вопрос
        updateQuestion();

        // Обработчик кнопки "Да"
        mTrueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(true);
            }
        });

        // Обработчик кнопки "Нет"
        mFalseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(false);
            }
        });


        mPrevButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex - 1 + mQuestionBank.length) % mQuestionBank.length;
                mIsDeceiver = false;
                updateQuestion();
            }
        });


        mNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                mIsDeceiver = false;
                updateQuestion();
            }
        });

        // ==================== ШАГ 10.2 ====================
        // ИЗМЕНЕНО: обработчик кнопки "Обмануть!"
        // Теперь использует startActivityForResult() вместо startActivity()
        mDeceitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
                Intent intent = DeceitActivity.newIntent(MainActivity.this, answerIsTrue);
                startActivityForResult(intent, REQUEST_CODE_DECEIT); // ИЗМЕНЕНО: ожидаем результат
            }
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Проверяем, что результат успешный
        if (resultCode != RESULT_OK) {
            return;
        }

        // Проверяем код запроса
        if (requestCode == REQUEST_CODE_DECEIT) {
            if (data != null) {
                mIsDeceiver = DeceitActivity.wasAnswerShown(data);
            }
        }
    }

    // Обновление текста вопроса
    private void updateQuestion() {
        int questionTextResId = mQuestionBank[mCurrentIndex].getTextResId();
        mQuestionTextView.setText(questionTextResId);
    }

    // ==================== ШАГ 11 ====================
    // ИЗМЕНЕНО: метод проверки ответа теперь учитывает флаг mIsDeceiver
    private void checkAnswer(boolean userPressedTrue) {
        boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
        int messageResId;

        // ДОБАВЛЕНО: проверка - если пользователь подсмотрел ответ
        if (mIsDeceiver) {
            messageResId = R.string.judgment_toast; // "Обманывать нельзя"
        } else {
            // Обычная проверка ответа
            if (userPressedTrue == answerIsTrue) {
                messageResId = R.string.correct_toast;
            } else {
                messageResId = R.string.incorrect_toast;
            }
        }

        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
    }
}