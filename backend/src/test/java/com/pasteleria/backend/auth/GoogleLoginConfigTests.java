package com.pasteleria.backend.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/* Con credenciales de prueba, el proveedor de Google queda configurado y
 * la ruta de autorización redirige al sitio real de Google. No se contacta
 * a Google durante la prueba.
 */
@SpringBootTest(properties = {
        "spring.security.oauth2.client.registration.google.client-id=cliente-de-prueba",
        "spring.security.oauth2.client.registration.google.client-secret=secreto-de-prueba",
        "spring.security.oauth2.client.registration.google.scope=openid,profile,email"
})
@AutoConfigureMockMvc
class GoogleLoginConfigTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void conCredencialesSeInformaGoogleYSeRedirigeAlProveedor() throws Exception {
        mvc.perform(get("/api/auth/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.googleHabilitado").value(true));

        MvcResult redireccion = mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location",
                        containsString("accounts.google.com")))
                .andReturn();

        /* Spring guarda la solicitud de autorización en la sesión HTTP
         * mientras se completa el viaje a Google y de vuelta.
         */
        assertThat(redireccion.getRequest().getSession(false)).isNotNull();
    }

    @Test
    void laApiSinSesionSigueRespondiendo401YNoRedirigeAGoogle() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }
}
