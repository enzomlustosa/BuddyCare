package com.example.buddycare.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.buddycare.R;
import com.example.buddycare.activities.AgendaActivity;
import com.example.buddycare.activities.HomeActivity;
import com.example.buddycare.activities.PetsActivity;
import com.example.buddycare.activities.ProfileActivity;

/**
 * Configura a barra de navegação inferior (Início, Pets, Agenda, Perfil) em todas as abas principais.
 */
public final class NavigationUtils {

    public static final int ABA_INICIO = 0;
    public static final int ABA_PETS = 1;
    public static final int ABA_AGENDA = 2;
    public static final int ABA_PERFIL = 3;

    private NavigationUtils() {
    }

    public static void configurarBarraInferior(Activity activity, int abaAtiva) {
        LinearLayout navInicio = activity.findViewById(R.id.navInicio);
        View pillInicio = activity.findViewById(R.id.navInicioPill);
        ImageView iconInicio = activity.findViewById(R.id.navInicioIcon);
        TextView labelInicio = activity.findViewById(R.id.navInicioLabel);

        LinearLayout navPets = activity.findViewById(R.id.navPets);
        View pillPets = activity.findViewById(R.id.navPetsPill);
        ImageView iconPets = activity.findViewById(R.id.navPetsIcon);
        TextView labelPets = activity.findViewById(R.id.navPetsLabel);

        LinearLayout navAgenda = activity.findViewById(R.id.navAgenda);
        View pillAgenda = activity.findViewById(R.id.navAgendaPill);
        ImageView iconAgenda = activity.findViewById(R.id.navAgendaIcon);
        TextView labelAgenda = activity.findViewById(R.id.navAgendaLabel);

        LinearLayout navPerfil = activity.findViewById(R.id.navPerfil);
        View pillPerfil = activity.findViewById(R.id.navPerfilPill);
        ImageView iconPerfil = activity.findViewById(R.id.navPerfilIcon);
        TextView labelPerfil = activity.findViewById(R.id.navPerfilLabel);

        aplicarEstadoAba(activity, pillInicio, iconInicio, labelInicio, abaAtiva == ABA_INICIO);
        aplicarEstadoAba(activity, pillPets, iconPets, labelPets, abaAtiva == ABA_PETS);
        aplicarEstadoAba(activity, pillAgenda, iconAgenda, labelAgenda, abaAtiva == ABA_AGENDA);
        aplicarEstadoAba(activity, pillPerfil, iconPerfil, labelPerfil, abaAtiva == ABA_PERFIL);

        if (navInicio != null) {
            navInicio.setOnClickListener(v -> navegarPara(activity, abaAtiva, ABA_INICIO, HomeActivity.class));
        }
        if (navPets != null) {
            navPets.setOnClickListener(v -> navegarPara(activity, abaAtiva, ABA_PETS, PetsActivity.class));
        }
        if (navAgenda != null) {
            navAgenda.setOnClickListener(v -> navegarPara(activity, abaAtiva, ABA_AGENDA, AgendaActivity.class));
        }
        if (navPerfil != null) {
            navPerfil.setOnClickListener(v -> navegarPara(activity, abaAtiva, ABA_PERFIL, ProfileActivity.class));
        }
    }

    private static void aplicarEstadoAba(Activity activity, View pill, ImageView icon,
                                         TextView label, boolean ativa) {
        if (pill != null) {
            pill.setBackgroundResource(ativa ? R.drawable.bg_nav_item_active : android.R.color.transparent);
        }
        int cor = ContextCompat.getColor(activity, ativa ? R.color.hot_pink : R.color.text_secondary);
        if (icon != null) {
            icon.setColorFilter(cor);
        }
        if (label != null) {
            label.setTextColor(cor);
        }
    }

    private static void navegarPara(Activity activity, int abaAtiva, int abaDestino, Class<?> destino) {
        if (abaAtiva == abaDestino) {
            return;
        }
        Intent intent = new Intent(activity, destino);
        if (abaDestino == ABA_INICIO) {
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        activity.startActivity(intent);
        if (abaAtiva != ABA_INICIO) {
            activity.finish();
        }
    }
}
