package ru.kusova.bookdepository;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.io.File;

public class FullImageDialogFragment extends DialogFragment {

    private static final String ARG_PHOTO_PATH = "photo_path";

    public static FullImageDialogFragment newInstance(String photoPath) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_PATH, photoPath);
        FullImageDialogFragment fragment = new FullImageDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_fullscreen_image, container, false);

        ImageView fullImageView = view.findViewById(R.id.full_image);

        String photoPath = getArguments().getString(ARG_PHOTO_PATH);

        if (photoPath != null) {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                Bitmap bitmap = PictureUtils.getScaledBitmap(photoPath, getActivity());
                fullImageView.setImageBitmap(bitmap);
            } else {
                fullImageView.setImageDrawable(null);
            }
        }

        fullImageView.setOnClickListener(v -> dismiss());

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }
}