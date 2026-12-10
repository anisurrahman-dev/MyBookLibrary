package com.example.mybooklibrary;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;


public class profile extends Fragment {

    ImageView ivProfileImage;
    TextView tvProfileName,tvProfileTotalBooks,tvProfileReadBooks,tvProfileUnreadBooks;
    LinearLayout btnMyBooks,btnReadingStats,btnFavorites,btnAppSettings,btnAboutApp,btnBackupRestore,btnFeedback;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View myView= inflater.inflate(R.layout.fragment_profile, container, false);

        ivProfileImage=myView.findViewById(R.id.ivProfileImage);

        tvProfileName=myView.findViewById(R.id.tvProfileName);
        tvProfileTotalBooks=myView.findViewById(R.id.tvProfileTotalBooks);
        tvProfileReadBooks=myView.findViewById(R.id.tvProfileReadBooks);
        tvProfileUnreadBooks=myView.findViewById(R.id.tvProfileUnreadBooks);

        btnMyBooks=myView.findViewById(R.id.btnMyBooks);
        btnReadingStats=myView.findViewById(R.id.btnReadingStats);
        btnFavorites=myView.findViewById(R.id.btnFavorites);
        btnAppSettings=myView.findViewById(R.id.btnAppSettings);
        btnAboutApp=myView.findViewById(R.id.btnAboutApp);
        btnBackupRestore=myView.findViewById(R.id.btnBackupRestore);
        btnFeedback=myView.findViewById(R.id.btnFeedback);


        lpadProfile();

        return myView;
    }
    //===============================================

    private void lpadProfile(){

        MSQLitedatabase msqLitedatabase=new MSQLitedatabase(getContext());
        Cursor cursor=msqLitedatabase.getBooks();

        int totalBooks=0;
        int readBooks=0;
        int unreadBooks=0;

        while (cursor.moveToNext()){

            totalBooks++;

            int isRead=cursor.getInt(7);

            if (isRead == 1){
                readBooks++;
            }else {
                unreadBooks++;
            }

        }
        cursor.close();

        tvProfileTotalBooks.setText(""+totalBooks);
        tvProfileReadBooks.setText(""+readBooks);
        tvProfileUnreadBooks.setText(""+unreadBooks);

        btnMyBooks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager=getParentFragmentManager();
                FragmentTransaction fragmentTransaction=fragmentManager.beginTransaction();
                fragmentTransaction.replace(R.id.frameLayout,new library());
                fragmentTransaction.commit();
            }
        });

        btnFavorites.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                library fragment = new library();
                fragment.favoriteOnly = true;

                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frameLayout, fragment)
                        .addToBackStack(null)
                        .commit();
            }
        });


        btnAboutApp.setOnClickListener(v -> {

            new AlertDialog.Builder(getContext())
                    .setTitle("About Book Library")
                    .setMessage(
                            "Book Library\n\n" +
                                    "Manage your personal book collection easily.\n\n" +
                                    "Features:\n" +
                                    "• Add and manage books\n" +
                                    "• Track reading progress\n" +
                                    "• Save favorite books\n" +
                                    "• Organize books by category\n\n" +
                                    "Version: 1.0.0\n\n" +
                                    "Developed by: Anisur Rahman"
                    )
                    .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                    .show();

        });


        btnAppSettings.setOnClickListener(v -> {

            SharedPreferences preferences = requireContext()
                    .getSharedPreferences("AppSettings", 0);

            boolean isDark = preferences.getBoolean("darkMode", false);

            Switch darkSwitch = new Switch(getContext());
            darkSwitch.setText("      Dark Mode");
            darkSwitch.setChecked(isDark);

            new AlertDialog.Builder(getContext())
                    .setTitle("App Settings")
                    .setView(darkSwitch)
                    .setPositiveButton("Save", (dialog, which) -> {

                        boolean darkMode = darkSwitch.isChecked();

                        preferences.edit()
                                .putBoolean("darkMode", darkMode)
                                .apply();

                        AppCompatDelegate.setDefaultNightMode(
                                darkMode
                                        ? AppCompatDelegate.MODE_NIGHT_YES
                                        : AppCompatDelegate.MODE_NIGHT_NO
                        );

                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        });

        btnFeedback.setOnClickListener(v -> {

            Intent intent = new Intent(Intent.ACTION_SENDTO);

            intent.setData(Uri.parse("mailto:mybook@gmail.com"));

            intent.putExtra(Intent.EXTRA_SUBJECT, "Book Library App Feedback");

            intent.putExtra(Intent.EXTRA_TEXT,
                    "App Feedback:\n\n");

            startActivity(Intent.createChooser(intent, "Send Feedback"));

        });


        btnBackupRestore.setOnClickListener(v -> {

            String[] options = {
                    "Backup Books",
                    "Restore Books"
            };

            new AlertDialog.Builder(requireContext())
                    .setTitle("Backup & Restore")
                    .setItems(options, (dialog, which) -> {

                        if (which == 0) {

                            backupBooks();

                        } else {

                            restoreBooks();

                        }

                    })
                    .show();
        });

        btnReadingStats.setOnClickListener(v -> {

            int total = Integer.parseInt(tvProfileTotalBooks.getText().toString());
            int read = Integer.parseInt(tvProfileReadBooks.getText().toString());
            int unread = Integer.parseInt(tvProfileUnreadBooks.getText().toString());

            int progress = 0;

            if (total > 0) {
                progress = (read * 100) / total;
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle("Reading Statistics")
                    .setMessage(
                            "Total Books: " + total + "\n\n" +
                                    "Read Books: " + read + "\n\n" +
                                    "Unread Books: " + unread + "\n\n" +
                                    "Reading Progress: " + progress + "%"
                    )
                    .setPositiveButton("OK", null)
                    .show();

        });

    }
//============================================

    private ActivityResultLauncher<Intent> backupLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == getActivity().RESULT_OK
                                && result.getData() != null) {

                            Uri uri = result.getData().getData();


                            try {

                                MSQLitedatabase database =
                                        new MSQLitedatabase(requireContext());

                                database.backupDatabase(uri, requireContext());

                                Toast.makeText(getContext(),
                                        "Backup Successful!",
                                        Toast.LENGTH_SHORT).show();

                            } catch (Exception e) {

                                Toast.makeText(getContext(),
                                        "Backup Failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }

                        }
                    }
            );


    private ActivityResultLauncher<Intent> restoreLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == android.app.Activity.RESULT_OK
                                && result.getData() != null) {

                            Uri uri = result.getData().getData();

                            new AlertDialog.Builder(requireContext())
                                    .setTitle("Restore Books")
                                    .setMessage("বর্তমান বইগুলোর তথ্য পরিবর্তিত হতে পারে। তুমি কি নিশ্চিত?")
                                    .setNegativeButton("Cancel", null)
                                    .setPositiveButton("Restore", (dialog, which) -> {

                                        try {

                                            MSQLitedatabase database =
                                                    new MSQLitedatabase(requireContext());

                                            database.restoreDatabase(uri, requireContext());

                                            Toast.makeText(getContext(),
                                                    "Restore Successful!",
                                                    Toast.LENGTH_SHORT).show();

                                            loadProfileStats();

                                        } catch (Exception e) {

                                            Toast.makeText(getContext(),
                                                    "Restore Failed: " + e.getMessage(),
                                                    Toast.LENGTH_LONG).show();
                                        }

                                    })
                                    .show();
                        }
                    }
            );

    private void backupBooks() {

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.setType("application/octet-stream");

        intent.putExtra(Intent.EXTRA_TITLE, "BookLibrary_Backup.db");

        backupLauncher.launch(intent);
    }

    //===============================================
    private void restoreBooks() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.setType("application/octet-stream");

        try {
            restoreLauncher.launch(intent);

        } catch (android.content.ActivityNotFoundException e) {

            Toast.makeText(requireContext(),
                    "এই ফোনে File Picker পাওয়া যাচ্ছে না।",
                    Toast.LENGTH_LONG).show();
        }
    }
    //====================================

    private void loadProfileStats() {

        MSQLitedatabase database =
                new MSQLitedatabase(requireContext());

        Cursor cursor = database.getBooks();

        int totalBooks = 0;
        int readBooks = 0;
        int unreadBooks = 0;

        while (cursor.moveToNext()) {

            totalBooks++;

            if (cursor.getInt(7) == 1) {
                readBooks++;
            } else {
                unreadBooks++;
            }
        }

        cursor.close();

        tvProfileTotalBooks.setText("" + totalBooks);
        tvProfileReadBooks.setText("" + readBooks);
        tvProfileUnreadBooks.setText("" + unreadBooks);
    }
    //======================================


}