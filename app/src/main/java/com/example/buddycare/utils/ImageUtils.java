package com.example.buddycare.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ImageUtils {

    private static final String PASTA_FOTOS = "fotos";

    public static void mostrarDialogoEscolhaFoto(Context context,
                                                 Runnable acaoCamera,
                                                 Runnable acaoGaleria) {
        String[] opcoes = {"Tirar foto com a câmera", "Escolher da galeria"};
        new AlertDialog.Builder(context)
                .setTitle("Selecionar foto")
                .setItems(opcoes, (dialog, which) -> {
                    if (which == 0) {
                        acaoCamera.run();
                    } else {
                        acaoGaleria.run();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    public static File criarArquivoCamera(Context context) {
        File pasta = new File(context.getFilesDir(), PASTA_FOTOS);
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
        String nomeArquivo = "cam_" + System.currentTimeMillis() + ".jpg";
        return new File(pasta, nomeArquivo);
    }

    public static Uri obterUriParaArquivo(Context context, File arquivo) {
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                arquivo
        );
    }

    public static String copiarImagemParaInterno(Context context, Uri uriOrigem) {
        if (uriOrigem == null) {
            return null;
        }
        try {
            File pasta = new File(context.getFilesDir(), PASTA_FOTOS);
            if (!pasta.exists()) {
                pasta.mkdirs();
            }
            File destino = new File(pasta, "gal_" + System.currentTimeMillis() + ".jpg");

            InputStream input = context.getContentResolver().openInputStream(uriOrigem);
            if (input == null) {
                return null;
            }
            FileOutputStream output = new FileOutputStream(destino);
            byte[] buffer = new byte[4096];
            int lido;
            while ((lido = input.read(buffer)) != -1) {
                output.write(buffer, 0, lido);
            }
            output.flush();
            output.close();
            input.close();

            return destino.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public static void carregarImagem(Context context, String caminhoOuDrawable,
                                      ImageView imageView, int placeholderResId) {
        if (caminhoOuDrawable == null || caminhoOuDrawable.trim().isEmpty()) {
            imageView.setImageResource(placeholderResId);
            return;
        }

        if (caminhoOuDrawable.startsWith("/")) {
            File arquivo = new File(caminhoOuDrawable);
            if (arquivo.exists()) {
                Bitmap bitmap = decodificarBitmapSeguro(arquivo.getAbsolutePath(), 800, 800);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }
        }

        int resId = context.getResources().getIdentifier(
                caminhoOuDrawable, "drawable", context.getPackageName());
        if (resId != 0) {
            imageView.setImageResource(resId);
        } else {
            imageView.setImageResource(placeholderResId);
        }
    }

    private static Bitmap decodificarBitmapSeguro(String caminho, int reqLargura, int reqAltura) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(caminho, options);

        int inSampleSize = 1;
        if (options.outHeight > reqAltura || options.outWidth > reqLargura) {
            int halfHeight = options.outHeight / 2;
            int halfWidth = options.outWidth / 2;
            while ((halfHeight / inSampleSize) >= reqAltura
                    && (halfWidth / inSampleSize) >= reqLargura) {
                inSampleSize *= 2;
            }
        }

        options.inJustDecodeBounds = false;
        options.inSampleSize = inSampleSize;
        return BitmapFactory.decodeFile(caminho, options);
    }
}
