package com.example.buddycare.utils;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.text.TextUtils;

import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.List;
import java.util.Locale;

/**
 * Utilitário simples para obter a cidade e o bairro atuais pelo GPS (FusedLocationProviderClient + Geocoder).
 */
public final class LocationUtils {

    public interface LocalizacaoCallback {
        void onLocalizacaoEncontrada(String cidade, String bairro, String resumoCidade);
        void onErro(String mensagem);
    }

    private LocationUtils() {
    }

    public static boolean temPermissaoLocalizacao(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static String[] permissoesLocalizacao() {
        return new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };
    }

    @SuppressLint("MissingPermission")
    public static void obterCidadeAtual(Activity activity, LocalizacaoCallback callback) {
        if (!temPermissaoLocalizacao(activity)) {
            callback.onErro("Permissão de localização não concedida.");
            return;
        }

        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(activity);
        client.getLastLocation()
                .addOnSuccessListener(activity, location -> {
                    if (location != null) {
                        converterCoordenadasEmCidade(activity, location, callback);
                    } else {
                        buscarPosicaoAtual(activity, client, callback);
                    }
                })
                .addOnFailureListener(e -> buscarPosicaoAtual(activity, client, callback));
    }

    @SuppressLint("MissingPermission")
    private static void buscarPosicaoAtual(Activity activity,
                                           FusedLocationProviderClient client,
                                           LocalizacaoCallback callback) {
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener(activity, location -> {
                    if (location != null) {
                        converterCoordenadasEmCidade(activity, location, callback);
                    } else {
                        callback.onErro("Ative o GPS do aparelho para obter a cidade.");
                    }
                })
                .addOnFailureListener(e ->
                        callback.onErro("Não foi possível obter a localização pelo GPS."));
    }

    private static void converterCoordenadasEmCidade(Activity activity,
                                                     Location location,
                                                     LocalizacaoCallback callback) {
        new Thread(() -> {
            String cidade = "";
            String bairro = "";
            String estado = "";

            try {
                Geocoder geocoder = new Geocoder(activity, new Locale("pt", "BR"));
                List<Address> enderecos = geocoder.getFromLocation(
                        location.getLatitude(), location.getLongitude(), 1);
                if (enderecos != null && !enderecos.isEmpty()) {
                    Address end = enderecos.get(0);
                    if (!TextUtils.isEmpty(end.getSubAdminArea())) {
                        cidade = end.getSubAdminArea();
                    } else if (!TextUtils.isEmpty(end.getLocality())) {
                        cidade = end.getLocality();
                    }
                    if (!TextUtils.isEmpty(end.getSubLocality())) {
                        bairro = end.getSubLocality();
                    } else if (!TextUtils.isEmpty(end.getThoroughfare())) {
                        bairro = end.getThoroughfare();
                    }
                    if (!TextUtils.isEmpty(end.getAdminArea())) {
                        estado = end.getAdminArea();
                    }
                }
            } catch (Exception ignored) {
            }

            final String cidadeFinal = TextUtils.isEmpty(cidade)
                    ? String.format(Locale.US, "GPS (%.4f, %.4f)",
                    location.getLatitude(), location.getLongitude())
                    : cidade;
            final String bairroFinal = bairro != null ? bairro : "";
            final String resumoFinal = (!TextUtils.isEmpty(cidade) && !TextUtils.isEmpty(estado))
                    ? cidade + " - " + estado
                    : cidadeFinal;

            activity.runOnUiThread(() ->
                    callback.onLocalizacaoEncontrada(cidadeFinal, bairroFinal, resumoFinal));
        }).start();
    }
}
