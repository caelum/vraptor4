---
title: Migrando de um projeto com VRaptor 3
---

# Migrando de um projeto com VRaptor 3

## Java 8 e CDI 2.0

Para utilizar o VRaptor é necessário possuir o JDK 8, 11 ou 17 e um Application Server ou Servlet Container que possua suporte ao Servlet 3.1 ou superior. Você pode ver quais são [aqui](/pt/docs/dependencias-e-pre-requisitos).


## Beans.xml

Como agora o VRaptor usa o CDI como container, para ele conseguir escanear suas classes você precisa adicionar o arquivo `beans.xml` dentro da pasta `META-INF/beans.xml` de seu projeto. Se você usa maven, adicione em `/src/main/resources/META-INF`. Você pode usar como exemplo o arquivo [beans.xml do nosso blank-project](https://github.com/caelum/vraptor4/blob/vraptor-parent-{{< version "vraptor" >}}/vraptor-blank-project/src/main/resources/META-INF/beans.xml).

## Containers IoC

A maior alteração do VRaptor é de usar o CDI (Context Dependency Injection). Com isso não é necessário mais usar os providers anteriores (Guice, Pico e Spring).

O CDI **exige** que cada classe possua o construtor padrão (sem argumentos). Sendo assim você deverá adicionar o construtor padrão em todos os componentes. E o construtor onde serão injetados os componentes deve possuir a anotação `@Inject`.

~~~
#!java
@Controller
public class MeuController {
	private final MeuComponente meuComponente;

	/**
	 * @deprecated CDI eyes only
	 */
	protected MeuController() {
		this(null);
	}

	@Inject
	public MeuController(MeuComponente meuComponente) {
		this.meuComponente = meuComponente;
	}
}
~~~

### Static scanning

Se você usava este recurso, ele não é mais necessário, pois o scanning de classes é feito de forma otmizada pelo CDI. Basta remover as configurações do seu build.


## Eventos de inicialização

No VRaptor 3, quando você anotava um componente com `@ApplicationScoped`, o código era executado na inicialização do sistema. Com o uso do CDI, agora é necessário observar o evento `VRaptorInitialized`:

~~~ 
#!java
@ApplicationScoped
public class PrintLog {

	@Inject
	private Logger logger;

	public void whenApplicationStarts(@Observes VRaptorInitialized initialized) {
		logger.info("My application is UP");
	}
}
~~~ 

## Alterações em assinaturas de métodos e classes

Muitas classes internas foram atualizadas ou removidas. Se você sobrescreveu algum comportamento interno do VRaptor, verifique em nossa _api docs_ as novas assinaturas.

Todos os métodos anotados com `@Deprecated` do VRaptor 3 foram removidos.

## OGNL

Se você usava o OGNL, ele não é mais suportado no VRaptor 4. Atualmente é suportado apenas o IOGI, que possui todas as funcionalidades do OGNL, além de suporte a `Set` e objetos imutáveis.

## Validação

A validação fluente foi removida, e agora você pode usar o Bean Validation. Para compatibilidade você pode usar os métodos `Validator.check(boolean, Message)` para efetuar validações mais simples.

A interface `Validator` foi alterada de pacote, e agora está localizada em `br.com.caelum.vraptor.validator.Validator`.

As classes filhas de `Message` foram alteradas. A classe `ValidationMessage` agora é `SimpleMessage` e o construtor foi alterado para `SimpleMessage(String param, String message, Object... params)`, mantendo assim compatibilidade com as demais implementações.

## Converters

Os converters localizados agora fazem parte do pacote padrão, e são registrados automaticamente. Portanto se você tiver a declaração do pacote `br.com.caelum.vraptor.converter.l10n` no seu web.xml, remova-o.

Os converters sofreram alterações, e agora não recebem mais o objeto `ResourceBundle` no método `convert`. Se você precisa usar algo baseado no `Locale`, você deve injetá-lo no construtor.

A interface Converter foi alterada de pacote, e agora está localizada em br.com.caelum.vraptor.converter.Converter.

## Remoção dos escopos

Nós removemos todos os antigos scopos do core do vraptor. No lugar deles, você pode usar os seguintes escopos definidos no pacote `javax.enterprise.context`:

~~~ 
#!java
@javax.enterprise.context.RequestScoped
@javax.enterprise.context.SessionScoped
@javax.enterprise.context.ApplicationScoped
@javax.enterprise.context.ConversationScoped
@javax.enterprise.context.Dependent
~~~ 

Uma alternativa simples para migrar os escopos é fazer um replace de `br.com.caelum.vraptor.ioc` para `javax.enterprise.context` nos imports.

## Fabricando de componentes

A interface `ComponentFactory` não existe mais. Desta forma você deve usar o `@Produces` do CDI. Veja mais no capítulo de componentes.

## Sobrescrevendo componentes

No VRaptor3 para sobrescrever os componentes era necessario apenas implementar ou estender a interface ou classe do componente. Por limitações no CDI é necessário agora anotar a sua classe com `@Specializes`, se ela estende uma classe do VRaptor. Se ela apenas implementa uma interface, use `@Alternative` e `@Priority`. Veja mais [aqui](/pt/docs/componentes/#sobrescrevendo-componentes).

## @Resource substituído pelo @Controller

A anotação `@Resource` foi substituída pela anotação `@Controller` e possui o mesmo efeito.

## Não existe mais a interface Localization

No lugar de receber a `Localization` e chamar os métodos `.getLocale()` ou `.getBundle()`, agora você pode injetar diretamente esses elementos, algo como:

~~~ 
#!java
public class MinhaClasse {

	@Inject
	private Locale locale;

	@Inject
	private ResourceBundle bundle;
}
~~~ 

A maior diferença é que onde você fazia: 

~~~ 
#!java
localization.getMessage("key");
~~~ 
 
Você vai chamar diretamente o `getString` do bundle:

~~~ 
#!java
bundle.getString("key");
~~~ 

## LinkTo

A funcionalidade LinkTo foi atualizada e agora suporta o uso de métodos nas chamadas. Sendo assim você deve converter todas as chamadas de `${linkTo[Controller].metodo[0, 1]}` para `${linkTo[Controller].metodo(0, 1)}`. Veja mais informações no capítulo sobre Views.

Pra facilitar a migração deixamos um `.sh` [aqui](https://gist.github.com/rponte/7546377), que você pode baixar e executar um sed de atualização da sintaxe (para linux e mac, em breve faremos algo pra windows).

## Serialização e deserialização

Para seguir com a especificação do HTML5, as datas em JSON usam o formato ISO8601. Em XML, apenas `Calendar` usa esse formato.

## Restfulie

Não é suportado mais no core do VRaptor, mas sim como [plugin](https://github.com/caelum/vraptor-restfulie), que não está disponível no Maven Central.
