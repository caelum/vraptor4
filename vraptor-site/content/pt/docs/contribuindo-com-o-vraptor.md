---
title: Contribuindo com o VRaptor
---

# Como contribuir com o VRaptor

## Participando das listas de discussão

Você pode responder às dúvidas dos outros usuários no <a href="http://stackoverflow.com/questions/tagged/vraptor">Stackoverflow</a> ou na nossa lista de discussão para usuários no <a href="http://groups.google.com/group/caelum-vraptor">Google Groups</a>.

## Colaborando com documentação

Você pode ajudar escrevendo Javadocs, melhorando o conteúdo do site, com alguma receita em nosso Cookbook ou com algum artigo em seu blog. A documentação do VRaptor está no subprojeto `vraptor-site` no Github. Mais informações <a href="https://github.com/caelum/vraptor4/tree/website/vraptor-site">aqui</a>. Para corrigir uma página deste site, envie seu pull request para o branch `website`. Para documentar uma funcionalidade que ainda não foi lançada, envie para o `master`.

## Reportando bugs e sugerindo novas funcionalidades

Se você encontrou um bug, avise a equipe de desenvolvimento do VRaptor usando a <a href="http://groups.google.com/group/caelum-vraptor">lista de discussão para usuários</a>. Se você quer sugerir o desenvolvimento de uma funcionalidade use a <a href="http://groups.google.com/group/caelum-vraptor-dev">lista para desenvolvedores</a>. Você também pode cadastrar uma <a href="http://github.com/caelum/vraptor4/issues">issue no Github</a>.

## Colaborando com código

Se você tem alguma melhoria que gostaria de ver no VRaptor, envie sua sugestão para os desenvolvedores na <a href="http://groups.google.com/group/caelum-vraptor-dev">lista de discussão</a>. Se você já implementou a melhoria, envie seu pull request pelo Github.

Você pode resolver umas das <a href="http://github.com/caelum/vraptor4/issues">issues cadastradas no Github</a>, enviando-nos um pull request com as suas alterações.

O VRaptor é um Framework Web MVC focado em simplicidade e facilidade de uso. Quando você implementar algo, cuide para seguir as boas práticas de Orientação a Objetos e baixo acoplamento, uso de composição ao invés de herança, convenção ao invés de configurações e um código bem estruturado. Não deixe, também, de escrever os Javadocs e classes de testes unitários.

Contribuições de funcionalidades como segurança, paginação, multitenant, e outros são muito bem vindos por meio de plugins e contribuições para o <a href="http://github.com/caelum/vraptor-contrib">vraptor-contrib</a>.

## Montando o ambiente 

O primeiro passo para começar a contribuir com código no VRaptor é fazer um fork do projeto. Acesse nosso <a href="https://github.com/caelum/vraptor4">projeto no Github</a> e faça um fork do projeto. Um fork, em poucas palavras, é uma cópia que você faz do nosso projeto. Assim você pode fazer todas as alterações que você quiser em seu fork, e quando quiser enviar essas alterações para nós, basta fazer um <b>pull request</b>.

Um <b>pull request</b> é uma ação que envia para nós as suas alterações. Assim nós podemos avaliar sua contribuição e dar algumas sugestões. Assim que sua contribuição estiver completa, nós podemos fazer um merge para assim estar disponível na próxima versão do VRaptor.

Todos os módulos do VRaptor usam o <a href="https://maven.apache.org/">Apache Maven</a>, que possui suporte nas principais IDEs. Depois que você fizer o clone do seu fork, basta importá-lo na sua IDE preferida como um <b>Maven project</b>.

Uma boa prática que sugerimos é deixar o branch `master` sempre atualizado com o código oficial do vraptor, e criar suas modificações sempre em um branch novo criado a partir do master. Desta forma quando você enviar um **pull request** para nós, você estará enviando sempre o código mais atualizado possível.
