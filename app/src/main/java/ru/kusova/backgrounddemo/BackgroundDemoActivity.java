package ru.kusova.backgrounddemo;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class BackgroundDemoActivity extends AppCompatActivity {

    // ==================== ТАЙМЕР ====================
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;

    // ==================== ФОНОВАЯ ЗАГРУЗКА ====================
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private LoadingTask mLoadingTask;

    // ==================== ТРИ ПАРАЛЛЕЛЬНЫЕ ЗАДАЧИ ====================
    private ProgressBar mProgressBar1, mProgressBar2, mProgressBar3;
    private TextView mProgressText1, mProgressText2, mProgressText3;
    private TextView mParallelResult;
    private Button mStartParallelButton;
    private List<ParallelTask> mParallelTasks = new ArrayList<>();
    private int mCompletedParallelCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimerUI();
        initLoadingUI();
        initParallelUI();
    }

    // =============================================================
    // ТАЙМЕР
    // =============================================================
    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });

        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        runTimer();
    }

    private void runTimer() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    // =============================================================
    // ФОНОВАЯ ЗАГРУЗКА
    // =============================================================
    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    private class LoadingTask extends AsyncTask<Integer, Integer, String> {
        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            for (int i = 1; i <= max; i++) {
                if (isCancelled()) {
                    return "Загрузка отменена";
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    return "Загрузка прервана";
                }
                publishProgress(i, max);
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            mStartLoadingButton.setEnabled(true);
        }
    }

    // =============================================================
    // ТРИ ПАРАЛЛЕЛЬНЫЕ ЗАДАЧИ
    // =============================================================
    private void initParallelUI() {
        mProgressBar1 = findViewById(R.id.progress_bar_1);
        mProgressBar2 = findViewById(R.id.progress_bar_2);
        mProgressBar3 = findViewById(R.id.progress_bar_3);

        mProgressText1 = findViewById(R.id.progress_text_1);
        mProgressText2 = findViewById(R.id.progress_text_2);
        mProgressText3 = findViewById(R.id.progress_text_3);

        mParallelResult = findViewById(R.id.parallel_result);
        mStartParallelButton = findViewById(R.id.start_parallel_button);

        mStartParallelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startParallelTasks();
            }
        });
    }

    private void startParallelTasks() {
        mCompletedParallelCount = 0;
        mParallelTasks.clear();

        mStartParallelButton.setEnabled(false);
        mParallelResult.setText("Выполнение 3 задач...");

        // Сбрасываем прогресс
        mProgressBar1.setProgress(0);
        mProgressBar2.setProgress(0);
        mProgressBar3.setProgress(0);
        mProgressText1.setText("Прогресс: 0%");
        mProgressText2.setText("Прогресс: 0%");
        mProgressText3.setText("Прогресс: 0%");

        // Создаём и запускаем 3 задачи
        ParallelTask task1 = new ParallelTask(1, mProgressBar1, mProgressText1);
        ParallelTask task2 = new ParallelTask(2, mProgressBar2, mProgressText2);
        ParallelTask task3 = new ParallelTask(3, mProgressBar3, mProgressText3);

        mParallelTasks.add(task1);
        mParallelTasks.add(task2);
        mParallelTasks.add(task3);

        task1.execute(100);
        task2.execute(100);
        task3.execute(100);
    }

    private synchronized void onParallelTaskCompleted() {
        mCompletedParallelCount++;
        if (mCompletedParallelCount == 3) {
            mParallelResult.setText("✅ Все 3 задачи успешно завершены!");
            mStartParallelButton.setEnabled(true);
        }
    }

    private class ParallelTask extends AsyncTask<Integer, Integer, String> {
        private int mTaskId;
        private ProgressBar mProgressBar;
        private TextView mProgressText;

        public ParallelTask(int taskId, ProgressBar progressBar, TextView progressText) {
            mTaskId = taskId;
            mProgressBar = progressBar;
            mProgressText = progressText;
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            for (int i = 1; i <= max; i++) {
                if (isCancelled()) {
                    return "Задача " + mTaskId + " отменена";
                }
                try {
                    Thread.sleep(30);
                } catch (InterruptedException e) {
                    return "Задача " + mTaskId + " прервана";
                }
                publishProgress(i, max);
            }
            return "Задача " + mTaskId + " завершена";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            onParallelTaskCompleted();
        }
    }

    // =============================================================
    // ЖИЗНЕННЫЙ ЦИКЛ
    // =============================================================
    @Override
    protected void onDestroy() {
        super.onDestroy();
        mTimerRunning = false;
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
        for (ParallelTask task : mParallelTasks) {
            if (task != null) {
                task.cancel(true);
            }
        }
    }
}