package cl.levelup.levelupbackend.security;

import cl.levelup.levelupbackend.controller.AuthController;
import cl.levelup.levelupbackend.controller.ApiExceptionHandler;
import cl.levelup.levelupbackend.controller.ProductoController;
import cl.levelup.levelupbackend.controller.AdminPedidoController;
import cl.levelup.levelupbackend.controller.PedidoController;
import cl.levelup.levelupbackend.service.PedidoService;
import cl.levelup.levelupbackend.controller.AdminUsuarioController;
import cl.levelup.levelupbackend.service.AdminUsuarioService;
import cl.levelup.levelupbackend.model.Producto;
import cl.levelup.levelupbackend.model.Rol;
import cl.levelup.levelupbackend.model.Usuario;
import cl.levelup.levelupbackend.repository.ProductoRepository;
import cl.levelup.levelupbackend.repository.DetallePedidoRepository;
import cl.levelup.levelupbackend.repository.UsuarioRepository;
import cl.levelup.levelupbackend.service.AuthService;
import cl.levelup.levelupbackend.service.ProductoService;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(SeguridadApiTest.Configuracion.class)
class SeguridadApiTest {

    @Autowired private WebApplicationContext contexto;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @DynamicPropertySource
    static void jwtTemporal(DynamicPropertyRegistry propiedades) {
        var clave = Jwts.SIG.HS256.key().build();
        propiedades.add("security.jwt.secret", () -> Base64.getEncoder().encodeToString(clave.getEncoded()));
        propiedades.add("security.jwt.duracion-segundos", () -> 3600);
    }

    @Test
    void aplicaRegistroLoginYPermisosEnLaCadenaReal() throws Exception {
        Map<Long, Usuario> usuarios = prepararUsuarios();
        prepararProductos();
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();

        String clave = UUID.randomUUID().toString();
        String registro = """
            {"nombre":"Cliente","apellido":"Local","rut":"11111111-1",
             "fechaNacimiento":"%s","correo":"CLIENTE@GMAIL.COM","contrasena":"%s","rol":"ADMINISTRADOR"}
            """.formatted(LocalDate.now().minusYears(25), clave);
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(registro))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.correo").value("cliente@gmail.com"))
            .andExpect(jsonPath("$.rut").value("111111111"))
            .andExpect(jsonPath("$.rol").value("CLIENTE"))
            .andExpect(jsonPath("$.contrasena").doesNotExist());
        String hash = usuarios.get(1L).getContrasena();
        assertNotEquals(clave, hash);
        assertTrue(passwordEncoder.matches(clave, hash));

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(registro))
            .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro.replace("CLIENTE@GMAIL.COM", "correo-invalido")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensaje").value(containsString("correo")));
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro.replace("11111111-1", "12345678-6")))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensaje").value(containsString("RUT")));
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro.replace("CLIENTE@GMAIL.COM", "cliente@duoc.cl.example.com")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro.replace("CLIENTE@GMAIL.COM", "profesor@profesor.duoc.cl").replace("11111111-1", "12.345.670-k")))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rut").value("12345670K"));
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro.replace("\"nombre\":\"Cliente\"", "\"nombre\":\"" + "A".repeat(51) + "\"")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciales("cliente@gmail.com", UUID.randomUUID().toString())))
            .andExpect(status().isUnauthorized());

        String ruta = "/api/productos";
        String origenLocal = "http://localhost:5173";
        mvc.perform(options(ruta)
                .header(HttpHeaders.ORIGIN, origenLocal)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origenLocal));
        mvc.perform(options(ruta)
                .header(HttpHeaders.ORIGIN, "https://externo.example")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));

        String datos = """
            {"nombre":"Mando","descripcion":"Producto local","categoria":"Accesorios",
             "precio":19.90,"stock":2,"imagen":"/assets/mando.png","codigo":"MAN-001","stockCritico":1}
            """;
        mvc.perform(get(ruta)).andExpect(status().isOk());
        mvc.perform(get(ruta + "/1")).andExpect(status().isOk());
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"));
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos)
                .header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido"))
            .andExpect(status().isUnauthorized());

        String cliente = iniciarSesion(mvc, "cliente@gmail.com", clave, "CLIENTE");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciales(" CLIENTE@GMAIL.COM ", clave)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.correo").value("cliente@gmail.com"));
        mvc.perform(post("/api/auth/renovar")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/renovar").header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido"))
            .andExpect(status().isUnauthorized());
        var renovacion = mvc.perform(post("/api/auth/renovar").header(HttpHeaders.AUTHORIZATION, "Bearer " + cliente))
            .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.rol").value("CLIENTE"))
            .andExpect(jsonPath("$.usuario.contrasena").doesNotExist()).andReturn();
        String renovado = JsonMapper.shared().readTree(renovacion.getResponse().getContentAsByteArray()).get("token").asString();
        assertNotEquals(cliente, renovado);
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + renovado))
            .andExpect(status().isForbidden());
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + cliente))
            .andExpect(status().isForbidden());
        mvc.perform(put(ruta + "/1").contentType(MediaType.APPLICATION_JSON).content(datos)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + cliente))
            .andExpect(status().isForbidden());
        mvc.perform(delete(ruta + "/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + cliente))
            .andExpect(status().isForbidden());

        usuarios.get(1L).setRol(Rol.VENDEDOR);
        String vendedor = iniciarSesion(mvc, "cliente@gmail.com", clave, "VENDEDOR");
        mvc.perform(get(ruta).header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/pedidos").header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isOk());
        mvc.perform(get("/api/pedidos/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isOk());
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos).header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isForbidden());
        mvc.perform(put(ruta + "/1").contentType(MediaType.APPLICATION_JSON).content(datos).header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isForbidden());
        mvc.perform(delete(ruta + "/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isForbidden());
        mvc.perform(patch("/api/admin/pedidos/1/estado").contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"CANCELADO\"}").header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/resumen").header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isForbidden());
        mvc.perform(put("/api/usuarios/me").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Vendedor\",\"apellido\":\"Local\"}")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + vendedor)).andExpect(status().isForbidden());

        // Simula el rol asignado por el operador en una base de datos de desarrollo.
        usuarios.get(1L).setRol(Rol.ADMINISTRADOR);
        String administrador = iniciarSesion(mvc, "cliente@gmail.com", clave, "ADMINISTRADOR");
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador))
            .andExpect(status().isCreated());
        mvc.perform(put(ruta + "/1").contentType(MediaType.APPLICATION_JSON).content(datos)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador))
            .andExpect(status().isOk());
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos.replace("19.90", "0").replace("Producto local", "").replace("/assets/mando.png", ""))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isCreated())
            .andExpect(jsonPath("$.precio").value(0)).andExpect(jsonPath("$.stockCritico").value(1));
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos.replace("19.90", "-1"))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isBadRequest());
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos.replace("\"stockCritico\":1", "\"stockCritico\":1.5"))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isBadRequest());
        mvc.perform(delete(ruta + "/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador))
            .andExpect(status().isNoContent());

        usuarios.get(1L).setRol(Rol.CLIENTE);
        mvc.perform(delete(ruta + "/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador))
            .andExpect(status().isForbidden());

        usuarios.get(1L).setRol(Rol.ADMINISTRADOR);
        String clientes = iniciarSesion(mvc, "profesor@profesor.duoc.cl", clave, "CLIENTE");
        mvc.perform(get("/api/admin/usuarios")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + clientes)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].contrasena").doesNotExist());
        String nuevoUsuario = "{\"usuario\":" + registro.replace("CLIENTE@GMAIL.COM", "vendedor@gmail.com") + ",\"rol\":\"VENDEDOR\"}";
        mvc.perform(post("/api/admin/usuarios").contentType(MediaType.APPLICATION_JSON).content(nuevoUsuario)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("VENDEDOR"))
            .andExpect(jsonPath("$.contrasena").doesNotExist());
        assertTrue(passwordEncoder.matches(clave, usuarios.get(3L).getContrasena()));
        mvc.perform(post("/api/admin/usuarios").contentType(MediaType.APPLICATION_JSON).content(nuevoUsuario)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isConflict());
        mvc.perform(post("/api/admin/usuarios").contentType(MediaType.APPLICATION_JSON).content(nuevoUsuario.replace("11111111-1", "12345678-6"))
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isBadRequest());
        String perfil = "{\"perfil\":{\"nombre\":\"Nombre actualizado\",\"apellido\":\"Local\"},\"rol\":\"CLIENTE\"}";
        mvc.perform(put("/api/admin/usuarios/3").contentType(MediaType.APPLICATION_JSON).content(perfil)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(3)).andExpect(jsonPath("$.correo").value("vendedor@gmail.com"));
        mvc.perform(put("/api/admin/usuarios/1").contentType(MediaType.APPLICATION_JSON).content(perfil)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isConflict());
        mvc.perform(post("/api/admin/usuarios").contentType(MediaType.APPLICATION_JSON)
            .content(nuevoUsuario.replace("vendedor@gmail.com", "otroadmin@gmail.com").replace("VENDEDOR", "ADMINISTRADOR"))
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isCreated());
        mvc.perform(put("/api/admin/usuarios/1").contentType(MediaType.APPLICATION_JSON).content(perfil)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador)).andExpect(status().isForbidden());
    }

    private Map<Long, Usuario> prepararUsuarios() {
        Map<Long, Usuario> usuarios = new HashMap<>();
        when(usuarioRepository.existsByCorreoIgnoreCase(anyString())).thenAnswer(invocacion ->
            usuarios.values().stream().anyMatch(u -> u.getCorreo().equalsIgnoreCase(invocacion.getArgument(0))));
        when(usuarioRepository.findByCorreoIgnoreCase(anyString())).thenAnswer(invocacion ->
            usuarios.values().stream().filter(u -> u.getCorreo().equalsIgnoreCase(invocacion.getArgument(0))).findFirst());
        when(usuarioRepository.findById(anyLong())).thenAnswer(invocacion ->
            Optional.ofNullable(usuarios.get(invocacion.<Long>getArgument(0))));
        when(usuarioRepository.findAllByOrderByNombreAsc()).thenAnswer(invocacion -> usuarios.values().stream()
            .sorted(java.util.Comparator.comparing(Usuario::getNombre)).toList());
        when(usuarioRepository.findByRolOrderByIdAsc(any(Rol.class))).thenAnswer(invocacion -> usuarios.values().stream()
            .filter(usuario -> usuario.getRol() == invocacion.getArgument(0))
            .sorted(java.util.Comparator.comparing(Usuario::getId)).toList());
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocacion -> {
            Usuario usuario = invocacion.getArgument(0);
            long id = usuarios.size() + 1L;
            ReflectionTestUtils.setField(usuario, "id", id);
            usuarios.put(id, usuario);
            return usuario;
        });
        return usuarios;
    }

    private void prepararProductos() {
        Producto producto = new Producto();
        ReflectionTestUtils.setField(producto, "id", 1L);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.buscarParaActualizar(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.saveAndFlush(any(Producto.class))).thenAnswer(invocacion -> {
            Producto guardado = invocacion.getArgument(0);
            if (guardado.getId() == null) {
                ReflectionTestUtils.setField(guardado, "id", 2L);
            }
            return guardado;
        });
    }

    private static String credenciales(String correo, String contrasena) {
        return JsonMapper.shared().writeValueAsString(Map.of("correo", correo, "contrasena", contrasena));
    }

    private static String iniciarSesion(MockMvc mvc, String correo, String clave, String rol) throws Exception {
        var resultado = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciales(correo, clave)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tipoToken").value("Bearer"))
            .andExpect(jsonPath("$.usuario.rol").value(rol))
            .andExpect(jsonPath("$.usuario.contrasena").doesNotExist())
            .andReturn();
        assertNull(resultado.getRequest().getSession(false));
        return JsonMapper.shared().readTree(resultado.getResponse().getContentAsByteArray()).get("token").asString();
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @Import({SecurityConfig.class, JwtService.class, AuthService.class, AuthController.class,
        ProductoService.class, ProductoController.class, ApiExceptionHandler.class, AdminPedidoController.class, PedidoController.class,
        AdminUsuarioController.class, AdminUsuarioService.class})
    static class Configuracion implements WebMvcConfigurer {

        @Override
        public void configureMessageConverters(HttpMessageConverters.ServerBuilder conversores) {
            // Mantiene la conversión estricta de enteros definida en application.yaml.
            conversores.withJsonConverter(new JacksonJsonHttpMessageConverter(
                JsonMapper.builder().disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT).build()));
        }

        @Bean
        PedidoService pedidoService() { return mock(PedidoService.class); }

        @Bean
        DetallePedidoRepository detallePedidoRepository() {
            return mock(DetallePedidoRepository.class);
        }

        @Bean
        UsuarioRepository usuarioRepository() {
            return mock(UsuarioRepository.class);
        }

        @Bean
        ProductoRepository productoRepository() {
            return mock(ProductoRepository.class);
        }
    }
}
