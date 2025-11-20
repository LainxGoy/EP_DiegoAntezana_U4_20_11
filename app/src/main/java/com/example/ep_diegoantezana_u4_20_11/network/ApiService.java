package com.example.ep_diegoantezana_u4_20_11.network;

import com.example.ep_diegoantezana_u4_20_11.data.model.Empresa;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.http.*;

import java.util.List;

public interface ApiService {
    @GET("Empresas")
    Call<List<Empresa>> getAllEmpresas();

    @GET("Empresas/{id}")
    Call<Empresa> getEmpresaById(@Path("id") int id);

    @POST("Empresas")
    Call<Empresa> createEmpresa(@Body Empresa empresa);

    @PUT("Empresas/{id}")
    Call<Empresa> updateEmpresa(@Path("id") int id, @Body Empresa empresa);

    @DELETE("Empresas/{id}")
    Call<Void> deleteEmpresa(@Path("id") int id);
}

