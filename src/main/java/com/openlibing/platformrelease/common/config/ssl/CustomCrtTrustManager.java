package com.openlibing.cicd.common.config.ssl;

import javax.net.ssl.X509TrustManager;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.CertificateParsingException;
import java.security.cert.X509Certificate;
import java.util.Date;

/**
 * crt证书验证
 */
public class CustomCrtTrustManager implements X509TrustManager {

    private X509Certificate[] trustedCerts;

    private String crlIdentifier;

    private String basicIdentifier;

    private String subjectIdentifier;

    // 构造函数，可以接受一个可信任的 CA 列表
    public CustomCrtTrustManager(X509Certificate[] trustedCerts,String crlIdentifier,String basicIdentifier,String subjectIdentifier) {
        this.trustedCerts = trustedCerts;
        this.crlIdentifier = crlIdentifier;
        this.basicIdentifier = basicIdentifier;
        this.subjectIdentifier = subjectIdentifier;
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
    }
    @Override
    public void checkClientTrusted(X509Certificate[] x509Certificates, String s) throws CertificateException {

    }

    @Override
    public void checkServerTrusted(X509Certificate[] certs, String s) throws CertificateException {
        if (certs == null || certs.length == 0) {
            throw new CertificateException("Certificate chain is empty");
        }

        X509Certificate cert = certs[0];

        // 1. 验证证书是否由受信任的CA签发
        checkIssuerTrusted(cert);

        // 2. 验证证书有效期
        checkValidity(cert);

        // 3. 验证证书的扩展属性中的密钥用法
        checkKeyUsage(cert);

        //4.校验是否被吊销
        checkCrl(cert);
    }

    private void checkCrl(X509Certificate cert) throws CertificateException{
        try {
            //没有相当于未吊销
            byte[] crlDP = cert.getExtensionValue(crlIdentifier);
            if (crlDP==null){
                return;
            }else {
                throw new CertificateException("Certificate issuer is not trusted");
            }
        }catch (Exception e){
            throw new CertificateException("Certificate issuer is not trusted");
        }

    }

    private void checkIssuerTrusted(X509Certificate cert) throws CertificateException {
        boolean isIssuerTrusted = false;
        for (X509Certificate trustedCert : trustedCerts) {
            try {
                cert.verify(trustedCert.getPublicKey());
                isIssuerTrusted = true;
                //比较颁发者主题
                if (!cert.getIssuerDN().getName().equals(trustedCert.getIssuerDN().getName())){
                    isIssuerTrusted = false;
                }
                break;
            } catch (Exception e) {
                throw new CertificateException("Certificate issuer is not trusted");
            }
        }
        if (!isIssuerTrusted) {
            throw new CertificateException("Certificate issuer is not trusted");
        }
    }



    // 验证证书有效期
    private void checkValidity(X509Certificate cert) throws CertificateException {
        try {
            cert.checkValidity(new Date());
        } catch (CertificateExpiredException | CertificateNotYetValidException e) {
            throw new CertificateException("Certificate is not valid: " + e.getMessage());
        }
    }


    // 验证证书的扩展属性中的密钥用法
    private void checkKeyUsage(X509Certificate cert) throws CertificateException {
        // 也可以验证证书的其他扩展属性，如扩展密钥用法（Extended Key Usage）
        try {
            // 检查是否包含基本约束（Basic Constraints）扩展
            try {
                byte[] extensionValue = cert.getExtensionValue(basicIdentifier);
                if (extensionValue==null){
                    throw new CertificateException("Failed to parse basic constraints1");
                }
            } catch (Exception e) {
                e.printStackTrace();
                throw new CertificateException("Failed to parse basic constraints2");
            }

            // 如果证书包含使用者密钥标识符（Subject Key Identifier）扩展
            for (X509Certificate trustedCert : trustedCerts) {
                try {
                    byte[] subjectKeyIdentifier = trustedCert.getExtensionValue(subjectIdentifier);

                    if ( subjectKeyIdentifier == null){
                        throw new CertificateException("Certificate contains Subject Key Identifier extension.");
                    }
                } catch (Exception e) {
                    throw new CertificateException("Certificate contains Subject Key Identifier extension.");
                }
            }


        } catch (CertificateParsingException e) {
            throw new CertificateException("Failed to parse extended key usage");
        }
    }
}
