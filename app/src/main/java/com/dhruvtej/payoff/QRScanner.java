package com.dhruvtej.payoff;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.common.InputImage;

import java.util.StringTokenizer;

public class QRScanner implements ImageAnalysis.Analyzer {
    private BarcodeScanner scanner = BarcodeScanning.getClient();
    private Context context;
    SharedPreferences curTransactionDetails;

    public QRScanner(Context context){
        this.context = context;
    }

    @Override
    public void analyze(ImageProxy imageProxy) {
        @SuppressWarnings("UnsafeOptInUsageError")
        android.media.Image mediaImage = imageProxy.getImage();
        if (mediaImage != null) {
            InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());

            scanner.process(image)
                    .addOnSuccessListener(barcodes -> {
                        for (com.google.mlkit.vision.barcode.common.Barcode barcode : barcodes) {
                            String rawValue = barcode.getRawValue();
                            if (rawValue != null) {
                                android.util.Log.d("QR_SCANNER", "QR Found: " + rawValue);
                                curTransactionDetails = ValuePassHelper.getEncryptedTransactionPrefs(context);
                                if(rawValue.startsWith("upi://") || rawValue.startsWith("UPI://")) {
                                    Uri uri = Uri.parse(rawValue);
                                    String pa = uri.getQueryParameter("pa");
                                    if ("upi".equalsIgnoreCase(uri.getScheme()) && "pay".equalsIgnoreCase(uri.getHost()) && pa != null && !pa.isBlank()) {
                                        SharedPreferences.Editor editor = curTransactionDetails.edit();
                                        editor.putString("UPI_ID", pa);
                                        String pn = uri.getQueryParameter("pn");
                                        String am = uri.getQueryParameter("am");
                                        String tn = uri.getQueryParameter("tn");
                                        if (pn != null) {
                                            editor.putString("PAYEE_NAME", pn);
                                            System.out.println("Detected payee name as: " + pn);
                                        }
                                        if (am != null) {
                                            editor.putString("AMOUNT", am);
                                            System.out.println("Detected amount as: " + am);
                                        }
                                        if (tn != null) {
                                            editor.putString("REMARK", tn);
                                            System.out.println("Detected remark as: " + tn);
                                        }
                                        editor.apply();
                                    } else {
                                        System.out.println("The QR is not a valid UPI QR. The contents say: " + rawValue);
                                        curTransactionDetails.edit().putString("TRANSACTION_FINISH", "-9").apply();
                                    }
                                } else {
                                    System.out.println("The QR is not a UPI QR. The contents say: " + rawValue);
                                    curTransactionDetails.edit().putString("TRANSACTION_FINISH", "-9").apply();
                                }
                            }
                        }
                    })
                    .addOnCompleteListener(task -> imageProxy.close()); // MUST close the proxy
        } else {
            imageProxy.close();
        }
    }


    void registerQRInfo(String token){
        if(token.startsWith("pn=")){
            String finalPayeeName = token.substring(3).replaceAll("%20", " ");
            curTransactionDetails.edit().putString("PAYEE_NAME", finalPayeeName).apply();
            System.out.println("Detected payee name as: " + token.substring(3));
        } else if(token.startsWith("am=")){
            curTransactionDetails.edit().putString("AMOUNT", token.substring(3)).apply();
            System.out.println("Detected amount as: " + token.substring(3));
        } else if(token.startsWith("tn=")){
            curTransactionDetails.edit().putString("REMARK", token.substring(3)).apply();
            System.out.println("Detected remark as: " + token.substring(3));
        }
    }

    /*private void showDialog(String title, String message, String type){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (!title.isBlank())
            builder.setTitle(title);
        builder.setMessage(message);
        if(type.isBlank()) {
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
        }
        AlertDialog dialog = builder.create();
        dialog.show();
    }*/
}
