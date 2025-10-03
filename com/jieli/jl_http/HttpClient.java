package com.jieli.jl_http;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.jieli.jl_http.bean.BaseResponse;
import com.jieli.jl_http.bean.LicenseResponse;
import com.jieli.jl_http.bean.UpgradeResponse;
import com.jieli.jl_http.converter.gson.GsonConverterFactory;
import com.jieli.jl_http.converter.string.StringConverterFactory;
import com.jieli.jl_http.interceptor.HeaderInterceptor;
import com.jieli.jl_http.interceptor.OkHttpLogging;
import com.jieli.jl_http.interfaces.ClientFunc;
import com.jieli.jl_http.interfaces.HttpApi;
import com.jieli.jl_http.interfaces.IActionListener;
import com.jieli.jl_http.util.ApiUtil;
import com.jieli.jl_http.util.Constant;
import com.jieli.jl_http.util.HttpCode;
import com.jieli.jl_http.util.JL_MD5;
import java.util.concurrent.TimeUnit;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/* loaded from: classes.dex */
public class HttpClient extends ClientFunc {
    private static HttpClient instance;
    private Context mContext;
    private Handler mHandler;
    private HttpApi mHttpApi;
    private Retrofit mRetrofit;
    private String token = "";
    private String licenseToken = "";

    private HttpClient(Context context, Retrofit retrofit, OkHttpClient okHttpClient) {
        if (context == null) {
            throw new NullPointerException("context can not be empty.");
        }
        this.mContext = context;
        okHttpClient = okHttpClient == null ? getDefaultOkHttpClient() : okHttpClient;
        if (retrofit == null) {
            this.mRetrofit = new Retrofit.Builder().baseUrl(Constant.BASE_URL).addConverterFactory(StringConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).client(okHttpClient).build();
        } else {
            this.mRetrofit = retrofit;
        }
        this.mHandler = new Handler(Looper.getMainLooper());
        this.mHttpApi = (HttpApi) this.mRetrofit.create(HttpApi.class);
    }

    public static HttpClient newInstance(Context context, Retrofit retrofit, OkHttpClient okHttpClient) {
        if (instance == null) {
            synchronized (HttpClient.class) {
                if (instance == null) {
                    instance = new HttpClient(context, retrofit, okHttpClient);
                }
            }
        }
        return instance;
    }

    public static HttpClient getInstance(Context context) {
        return newInstance(context, null, null);
    }

    public Retrofit getRetrofit() {
        return this.mRetrofit;
    }

    public String getToken() {
        return this.token;
    }

    public String getLicenseToken() {
        return this.licenseToken;
    }

    public OkHttpClient getDefaultOkHttpClient() {
        HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor(new OkHttpLogging());
        httpLoggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return new OkHttpClient.Builder().connectionPool(new ConnectionPool(5, 30L, TimeUnit.SECONDS)).addInterceptor(httpLoggingInterceptor).addInterceptor(new HeaderInterceptor()).connectTimeout(5L, TimeUnit.SECONDS).readTimeout(5L, TimeUnit.SECONDS).writeTimeout(5L, TimeUnit.SECONDS).build();
    }

    @Override // com.jieli.jl_http.interfaces.ClientFunc
    public void queryUpgradeFile(String str, String str2, final IActionListener<UpgradeResponse[]> iActionListener) throws PackageManager.NameNotFoundException {
        if (this.mHttpApi == null) {
            notifyErrorEvent(iActionListener, 1000, HttpCode.translateErrorMsg(1000));
            return;
        }
        String metaMsg = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_KEY);
        String metaMsg2 = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_SECRET_KEY);
        String jLTimestamp = JL_MD5.getJLTimestamp();
        if (!ApiUtil.checkIsEmpty(metaMsg) && !ApiUtil.checkIsEmpty(str) && !ApiUtil.checkIsEmpty(str2)) {
            this.mHttpApi.queryUpgradeFile(metaMsg, JL_MD5.getJLNonce(metaMsg, metaMsg2, jLTimestamp), jLTimestamp, this.token, str, str2).enqueue(new Callback<String>() { // from class: com.jieli.jl_http.HttpClient.1
                public void onResponse(Call<String> call, Response<String> response) {
                    if (response.isSuccessful()) {
                        BaseResponse baseResponseFromJsonString = HttpClient.this.fromJsonString((String) response.body(), UpgradeResponse.class);
                        if (baseResponseFromJsonString == null) {
                            HttpClient.this.notifyErrorEvent(iActionListener, 1004, HttpCode.translateErrorMsg(1004));
                            return;
                        } else if (baseResponseFromJsonString.isSuccessful()) {
                            HttpClient.this.notifySuccessEvent(iActionListener, (UpgradeResponse[]) baseResponseFromJsonString.getMessage());
                            return;
                        } else {
                            HttpClient.this.notifyErrorEvent(iActionListener, baseResponseFromJsonString.getStatus(), (String) baseResponseFromJsonString.getMessage());
                            return;
                        }
                    }
                    HttpClient.this.notifyErrorEvent(iActionListener, 1003, "response code : " + response.code());
                }

                public void onFailure(Call<String> call, Throwable th) {
                    HttpClient.this.notifyErrorEvent(iActionListener, 1002, th.getMessage());
                }
            });
        } else {
            notifyErrorEvent(iActionListener, 1001, HttpCode.translateErrorMsg(1001));
        }
    }

    @Override // com.jieli.jl_http.interfaces.ClientFunc
    public void checkDeviceLicense(String str, final IActionListener<String> iActionListener) {
        if (this.mHttpApi == null) {
            notifyErrorEvent(iActionListener, 1000, HttpCode.translateErrorMsg(1000));
            return;
        }
        String metaMsg = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_KEY);
        String metaMsg2 = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_SECRET_KEY);
        String jLTimestamp = JL_MD5.getJLTimestamp();
        if (!ApiUtil.checkIsEmpty(metaMsg) && !ApiUtil.checkIsEmpty(str)) {
            this.mHttpApi.checkDeviceLicense(metaMsg, JL_MD5.getJLNonce(metaMsg, metaMsg2, jLTimestamp), jLTimestamp, str).enqueue(new Callback<String>() { // from class: com.jieli.jl_http.HttpClient.2
                public void onResponse(Call<String> call, Response<String> response) {
                    if (response.isSuccessful()) {
                        BaseResponse baseResponseFromJsonString = HttpClient.this.fromJsonString((String) response.body(), String.class);
                        if (baseResponseFromJsonString == null) {
                            HttpClient.this.notifyErrorEvent(iActionListener, 1004, HttpCode.translateErrorMsg(1004));
                            return;
                        }
                        if (baseResponseFromJsonString.isSuccessful()) {
                            HttpClient.this.licenseToken = (String) baseResponseFromJsonString.getMessage();
                            HttpClient httpClient = HttpClient.this;
                            httpClient.notifySuccessEvent(iActionListener, httpClient.licenseToken);
                            return;
                        }
                        HttpClient.this.notifyErrorEvent(iActionListener, baseResponseFromJsonString.getStatus(), (String) baseResponseFromJsonString.getMessage());
                        return;
                    }
                    HttpClient.this.notifyErrorEvent(iActionListener, 1003, "response code : " + response.code());
                }

                public void onFailure(Call<String> call, Throwable th) {
                    HttpClient.this.notifyErrorEvent(iActionListener, 1002, th.getMessage());
                }
            });
        } else {
            notifyErrorEvent(iActionListener, 1001, HttpCode.translateErrorMsg(1001));
        }
    }

    @Override // com.jieli.jl_http.interfaces.ClientFunc
    public void gainRealLicense(String str, String str2, final IActionListener<LicenseResponse> iActionListener) {
        if (this.mHttpApi == null) {
            notifyErrorEvent(iActionListener, 1000, HttpCode.translateErrorMsg(1000));
            return;
        }
        String metaMsg = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_KEY);
        String metaMsg2 = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_SECRET_KEY);
        if (!ApiUtil.checkIsEmpty(metaMsg) && !ApiUtil.checkIsEmpty(str)) {
            if (ApiUtil.checkIsEmpty(str2)) {
                notifyErrorEvent(iActionListener, HttpCode.ERROR_LICENSE_TOKEN_EMPTY, HttpCode.translateErrorMsg(HttpCode.ERROR_LICENSE_TOKEN_EMPTY));
                return;
            } else {
                String jLTimestamp = JL_MD5.getJLTimestamp();
                this.mHttpApi.gainRealLicense(metaMsg, JL_MD5.getJLNonce(metaMsg, metaMsg2, jLTimestamp), jLTimestamp, str, str2).enqueue(new Callback<String>() { // from class: com.jieli.jl_http.HttpClient.3
                    public void onResponse(Call<String> call, Response<String> response) {
                        if (response.isSuccessful()) {
                            BaseResponse baseResponseFromJsonString = HttpClient.this.fromJsonString((String) response.body(), LicenseResponse.class);
                            if (baseResponseFromJsonString == null) {
                                HttpClient.this.notifyErrorEvent(iActionListener, 1004, HttpCode.translateErrorMsg(1004));
                                return;
                            } else if (baseResponseFromJsonString.isSuccessful()) {
                                HttpClient.this.notifySuccessEvent(iActionListener, (LicenseResponse) baseResponseFromJsonString.getMessage());
                                return;
                            } else {
                                HttpClient.this.notifyErrorEvent(iActionListener, baseResponseFromJsonString.getStatus(), (String) baseResponseFromJsonString.getMessage());
                                return;
                            }
                        }
                        HttpClient.this.notifyErrorEvent(iActionListener, 1003, "response code : " + response.code());
                    }

                    public void onFailure(Call<String> call, Throwable th) {
                        HttpClient.this.notifyErrorEvent(iActionListener, 1002, th.getMessage());
                    }
                });
                return;
            }
        }
        notifyErrorEvent(iActionListener, 1001, HttpCode.translateErrorMsg(1001));
    }

    @Override // com.jieli.jl_http.interfaces.ClientFunc
    public void notifyServerLicenseNotMatch(String str, String str2, String str3, String str4, final IActionListener<String> iActionListener) {
        if (this.mHttpApi == null) {
            notifyErrorEvent(iActionListener, 1000, HttpCode.translateErrorMsg(1000));
            return;
        }
        String metaMsg = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_KEY);
        String metaMsg2 = ApiUtil.getMetaMsg(this.mContext, ApiUtil.JL_API_SECRET_KEY);
        if (!ApiUtil.checkIsEmpty(metaMsg) && !ApiUtil.checkIsEmpty(str) && !ApiUtil.checkIsEmpty(str2) && !ApiUtil.checkIsEmpty(str3) && !ApiUtil.checkIsEmpty(str4)) {
            String jLTimestamp = JL_MD5.getJLTimestamp();
            this.mHttpApi.notifyServerLicenseNotMatch(metaMsg, JL_MD5.getJLNonce(metaMsg, metaMsg2, jLTimestamp), jLTimestamp, str, str2, str3, str4).enqueue(new Callback<String>() { // from class: com.jieli.jl_http.HttpClient.4
                public void onResponse(Call<String> call, Response<String> response) {
                    if (response.isSuccessful()) {
                        BaseResponse baseResponseFromJsonString = HttpClient.this.fromJsonString((String) response.body(), String.class);
                        if (baseResponseFromJsonString == null) {
                            HttpClient.this.notifyErrorEvent(iActionListener, 1004, HttpCode.translateErrorMsg(1004));
                            return;
                        } else if (baseResponseFromJsonString.isSuccessful()) {
                            HttpClient.this.notifySuccessEvent(iActionListener, (String) baseResponseFromJsonString.getMessage());
                            return;
                        } else {
                            HttpClient.this.notifyErrorEvent(iActionListener, baseResponseFromJsonString.getStatus(), (String) baseResponseFromJsonString.getMessage());
                            return;
                        }
                    }
                    HttpClient.this.notifyErrorEvent(iActionListener, 1003, "response code : " + response.code());
                }

                public void onFailure(Call<String> call, Throwable th) {
                    HttpClient.this.notifyErrorEvent(iActionListener, 1002, th.getMessage());
                }
            });
        } else {
            notifyErrorEvent(iActionListener, 1001, HttpCode.translateErrorMsg(1001));
        }
    }

    public void release() {
        this.mHandler.removeCallbacksAndMessages(null);
        this.mContext = null;
        instance = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public <T> void notifySuccessEvent(final IActionListener iActionListener, final T t) {
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.post(new Runnable() { // from class: com.jieli.jl_http.HttpClient.5
                @Override // java.lang.Runnable
                public void run() {
                    IActionListener iActionListener2 = iActionListener;
                    if (iActionListener2 != null) {
                        iActionListener2.onSuccess(t);
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyErrorEvent(final IActionListener iActionListener, final int i, final String str) {
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.post(new Runnable() { // from class: com.jieli.jl_http.HttpClient.6
                @Override // java.lang.Runnable
                public void run() {
                    IActionListener iActionListener2 = iActionListener;
                    if (iActionListener2 != null) {
                        iActionListener2.onError(i, str);
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public BaseResponse fromJsonString(String str, Class cls) {
        TypeToken typeToken;
        if (ApiUtil.checkIsEmpty(str)) {
            return null;
        }
        try {
            if (cls.equals(UpgradeResponse.class)) {
                typeToken = new TypeToken<BaseResponse<UpgradeResponse[]>>() { // from class: com.jieli.jl_http.HttpClient.7
                };
            } else if (cls.equals(LicenseResponse.class)) {
                typeToken = new TypeToken<BaseResponse<LicenseResponse>>() { // from class: com.jieli.jl_http.HttpClient.8
                };
            } else {
                typeToken = new TypeToken<BaseResponse<String>>() { // from class: com.jieli.jl_http.HttpClient.9
                };
            }
            return (BaseResponse) new GsonBuilder().create().fromJson(str, typeToken.getType());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
