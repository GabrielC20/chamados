package facemp.edu.br.chamados;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;

import java.util.List;
import java.util.Locale;

public class LocalizacaoUtil {

    public static String getEndereco(Context context, double lat, double lng) {
        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> enderecos = geocoder.getFromLocation(lat, lng, 1);

            if (enderecos != null && !enderecos.isEmpty()) {
                Address endereco = enderecos.get(0);

                String cidade = endereco.getLocality();
                String bairro = endereco.getSubLocality();
                String rua = endereco.getThoroughfare();

                return (rua != null ? rua + ", " : "")
                        + (bairro != null ? bairro + " " : "")
                        + (cidade != null ? cidade : "");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Local desconhecido";
    }
}

