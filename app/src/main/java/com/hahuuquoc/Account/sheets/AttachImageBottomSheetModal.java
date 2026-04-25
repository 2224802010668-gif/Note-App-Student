package com.hahuuquoc.Account.sheets;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.hahuuquoc.hahuuquoc.R;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AttachImageBottomSheetModal extends BottomSheetDialogFragment {

    // Bundle
    Bundle bundle;

    String currentPhotoPath;
    private Uri cameraImageUri;

    // REQUEST CODES (dùng cho callback về Activity)
    private static final int REQUEST_STORAGE_PERMISSION_CODE = 1;
    private static final int REQUEST_CAMERA_PERMISSION_CODE = 2;
    public static final int REQUEST_SELECT_IMAGE_FROM_GALLERY_CODE = 4;
    public static final int REQUEST_CAMERA_IMAGE_CODE = 5;
    public static final int REQUEST_SELECT_VIDEO_FROM_GALLERY_CODE = 6;

    public interface OnChooseImageListener {
        void onChooseImageListener(int requestCode, Bitmap bitmap, Uri uri);
    }

    public interface OnChooseVideoListener {
        void onChooseVideoListener(int requestCode, Uri uri);
    }

    OnChooseImageListener onChooseImageListener;
    OnChooseVideoListener onChooseVideoListener;

    // ── ActivityResultLauncher cho chọn ảnh từ thư viện ──────────────────────
    private final ActivityResultLauncher<Intent> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        try {
                            InputStream inputStream = requireContext().getContentResolver().openInputStream(selectedImageUri);
                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                            onChooseImageListener.onChooseImageListener(REQUEST_SELECT_IMAGE_FROM_GALLERY_CODE, bitmap, selectedImageUri);
                            dismiss();
                        } catch (Exception e) {
                            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    // ── ActivityResultLauncher cho chụp ảnh bằng camera ─────────────────────
    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                    if (cameraImageUri != null) {
                        try {
                            InputStream inputStream = requireContext().getContentResolver().openInputStream(cameraImageUri);
                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                            onChooseImageListener.onChooseImageListener(REQUEST_CAMERA_IMAGE_CODE, bitmap, cameraImageUri);
                            dismiss();
                        } catch (Exception e) {
                            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    // ── ActivityResultLauncher cho chọn video ────────────────────────────────
    private final ActivityResultLauncher<Intent> pickVideoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedVideoUri = result.getData().getData();
                    if (selectedVideoUri != null) {
                        onChooseVideoListener.onChooseVideoListener(REQUEST_SELECT_VIDEO_FROM_GALLERY_CODE, selectedVideoUri);
                        dismiss();
                    }
                }
            });

    // ── ActivityResultLauncher yêu cầu quyền ────────────────────────────────
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    requestSelectImage();
                } else {
                    Toast.makeText(getContext(), getString(R.string.permission_denied), Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    requestCaptureImage();
                } else {
                    Toast.makeText(getContext(), getString(R.string.permission_denied), Toast.LENGTH_SHORT).show();
                }
            });

    public AttachImageBottomSheetModal() {
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            onChooseImageListener = (OnChooseImageListener) context;
        } catch (final ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement onChooseImageListener");
        }

        try {
            onChooseVideoListener = (OnChooseVideoListener) context;
        } catch (final ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement onChooseVideoListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.attach_image_bottom_sheet_modal, container, false);

        bundle = new Bundle();

        // take a photo
        LinearLayout takePhoto = view.findViewById(R.id.take_photo);
        takePhoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            } else {
                requestCaptureImage();
            }
        });

        // select image from gallery
        LinearLayout selectImageFromGallery = view.findViewById(R.id.select_image_from_gallery);
        selectImageFromGallery.setOnClickListener(v -> {
            // Android 13+ dùng READ_MEDIA_IMAGES, Android cũ dùng READ_EXTERNAL_STORAGE
            String readPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? Manifest.permission.READ_MEDIA_IMAGES
                    : Manifest.permission.READ_EXTERNAL_STORAGE;

            if (ContextCompat.checkSelfPermission(requireContext(), readPermission)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(readPermission);
            } else {
                requestSelectImage();
            }
        });

        // select video from gallery
        LinearLayout selectVideoFromGallery = view.findViewById(R.id.select_video_from_gallery);
        selectVideoFromGallery.setOnClickListener(v -> {
            String readPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? Manifest.permission.READ_MEDIA_VIDEO
                    : Manifest.permission.READ_EXTERNAL_STORAGE;

            if (ContextCompat.checkSelfPermission(requireContext(), readPermission)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(readPermission);
            } else {
                requestSelectVideo();
            }
        });

        return view;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * Mở thư viện ảnh để chọn ảnh
     */
    private void requestSelectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        try {
            pickImageLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "Không tìm thấy ứng dụng thư viện ảnh", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Mở thư viện video để chọn video
     */
    private void requestSelectVideo() {
        Intent intent = new Intent();
        intent.setType("video/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        try {
            pickVideoLauncher.launch(Intent.createChooser(intent, "Chọn Video"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "Không tìm thấy ứng dụng thư viện video", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Mở camera để chụp ảnh
     */
    private void requestCaptureImage() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
            File file = null;
            try {
                file = createImageFile();
            } catch (IOException e) {
                Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
            }

            if (file != null) {
                cameraImageUri = FileProvider.getUriForFile(
                        requireContext(),
                        requireContext().getPackageName() + ".provider",
                        file
                );
                intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
                try {
                    cameraLauncher.launch(intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    /**
     * Tạo file ảnh tạm để lưu từ camera
     */
    private File createImageFile() throws IOException {
        @SuppressLint("SimpleDateFormat")
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";

        // Lưu vào app-specific storage (không cần quyền WRITE_EXTERNAL_STORAGE)
        File storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);

        currentPhotoPath = image.getAbsolutePath();
        return image;
    }
}