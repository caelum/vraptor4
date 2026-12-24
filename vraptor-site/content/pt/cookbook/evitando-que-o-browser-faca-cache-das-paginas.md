---
title: Evitando que o browser faça cache das páginas
---

# Evitando que o browser faça cache das páginas

## por Otávio Garcia e Lucas Cavalcanti

Este interceptor indica ao browser para não efetuar cache das páginas, adicionando headers indicando que a página atual está expirada.

~~~
#!java
@Intercepts
public class NoCacheInterceptor {

    private final HttpServletResponse response;

    /**
     * @deprecated CDI eyes only
     */
    protected NoCacheInterceptor(){
        this(null);
    }

    @Inject
    public NoCacheInterceptor(HttpServletResponse response) {
        this.response = response;
    }

    @BeforeCall
    public void intercept() {

        // set the expires to past
        response.setHeader("Expires", "Wed, 31 Dec 1969 21:00:00 GMT");

        // no-cache headers for HTTP/1.1
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");

        // no-cache headers for HTTP/1.1 (IE)
        response.addHeader("Cache-Control", "post-check=0, pre-check=0");

        // no-cache headers for HTTP/1.0
        response.setHeader("Pragma", "no-cache");
    }
}
~~~

Você pode também criar uma anotação para que apenas as classes anotadas evitem o cache.

~~~
#!java
@Target({ElementType.METHOD, ElementType.TYPE})
@Documented
@Retention(RetentionPolicy.RUNTIME)
public @interface NoCache {

}
~~~

E anotar o interceptor com a anotação `@AcceptsWithAnnotations(NoCache.class)`:

~~~
#!java
@Intercepts
@AcceptsWithAnnotations(NoCache.class)
public class NoCacheInterceptor {

}
~~~
