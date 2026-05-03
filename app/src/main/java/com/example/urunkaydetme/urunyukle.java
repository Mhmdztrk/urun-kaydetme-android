package com.example.urunkaydetme;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.text.DateFormat;
import java.util.Calendar;




public class urunyukle extends AppCompatActivity {

    ImageView uploadImage;
    Button saveButton , barkod;
    EditText uploadTopic, uploadDesc, uploadLang;
    String imageURL;
    Uri uri;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_urunyukle);

        uploadImage = findViewById(R.id.uploadImage);
        uploadDesc = findViewById(R.id.urunismi);
        uploadTopic = findViewById(R.id.urunbarkodu);
        uploadLang = findViewById(R.id.urunadedi);
        saveButton = findViewById(R.id.saveButton);
        barkod = findViewById(R.id.barkod);


        barkod.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Barkod tarayıcıyı başlat
                new IntentIntegrator(urunyukle.this).initiateScan();
            }
        });





        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent data = result.getData();
                            uri = data.getData();
                            uploadImage.setImageURI(uri);
                        } else {
                            Toast.makeText(urunyukle.this, "Resim Eklenmedi", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        uploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveData();
            }
        });

    }
    public void saveData() {

        if (uri == null || uploadTopic.getText().toString().trim().isEmpty() ||
                uploadDesc.getText().toString().trim().isEmpty() ||
                uploadLang.getText().toString().trim().isEmpty()) {
            Toast.makeText(urunyukle.this, "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show();
            return;
        }

        // Ürün barkodu ve ürün adedinin sayısal olup olmadığını kontrol et
        try {
            Integer.parseInt(uploadTopic.getText().toString()); // Ürün barkodu
            Integer.parseInt(uploadLang.getText().toString());  // Ürün adedi
        } catch (NumberFormatException e) {
            Toast.makeText(urunyukle.this, "Ürün barkodu ve ürün adedi sayısal olmalıdır", Toast.LENGTH_SHORT).show();
            return;
        }

        StorageReference storageReference = FirebaseStorage.getInstance().getReference().child("Android Images")
                .child(uri.getLastPathSegment());

        AlertDialog.Builder builder = new AlertDialog.Builder(urunyukle.this);
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout);
        AlertDialog dialog = builder.create();
        dialog.show();

        storageReference.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {

                Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();
                while (!uriTask.isComplete()) ;
                Uri urlImage = uriTask.getResult();
                imageURL = urlImage.toString();
                uploadData();
                dialog.dismiss();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                dialog.dismiss();
            }
        });
    }
    public void uploadData(){

        String title = uploadTopic.getText().toString();
        String desc = uploadDesc.getText().toString();
        String lang = uploadLang.getText().toString();

        verisinifi verisinifi = new verisinifi(title, desc, lang, imageURL);

        //We are changing the child from title to currentDate,
        // because we will be updating title as well and it may affect child value.




        String currentDate = DateFormat.getDateTimeInstance().format(Calendar.getInstance().getTime());

        FirebaseDatabase.getInstance().getReference("Android Tutorials").child(currentDate)
                .setValue(verisinifi).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()){
                            Toast.makeText(urunyukle.this, "Kaydedildi", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(urunyukle.this, e.getMessage().toString(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Barkod okuyucudan gelen sonuçları işle
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() == null) {
                // Barkod okuma iptal edildi
                Toast.makeText(this, "Barkod okuma iptal edildi", Toast.LENGTH_SHORT).show();
            } else {
                // Barkod başarıyla okundu, EditText'e yazdır
                String barcodeData = result.getContents();
                uploadTopic.setText(barcodeData);
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }
}