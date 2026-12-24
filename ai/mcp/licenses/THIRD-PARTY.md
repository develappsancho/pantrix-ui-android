<!--
Written by hand, and read against the jar at every build (BundleLicensesTask): a module the jar bundles that no list
below names, a module a list names that the jar does not bundle, and a path under META-INF/licenses/ that the jar does
not hold stop the build. A licence's text that no bundled jar holds is put beside this file, under the path it takes
after META-INF/licenses/.
-->
# Third-party software in Pantrix UI Android's MCP server

`mcp-<version>-all.jar`, the jar that runs the server by itself, bundles the libraries below, each under its own
licence. Pantrix UI Android, the server's own code and the documents it carries, is under the Apache License 2.0, whose
text is `META-INF/LICENSE`; that text is the licence of every library below under the Apache License 2.0 too. The texts
of the other licences, and the licence files the bundled jars hold, are under `META-INF/licenses/`.

## Kotlin

<https://kotlinlang.org>. The Apache License 2.0.

- `org.jetbrains.kotlin:kotlin-stdlib`
- `org.jetbrains.kotlin:kotlin-reflect`

## JetBrains Java Annotations

<https://github.com/JetBrains/java-annotations>. The Apache License 2.0.

- `org.jetbrains:annotations`

## kotlinx.coroutines

<https://github.com/Kotlin/kotlinx.coroutines>. The Apache License 2.0.

- `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm`
- `org.jetbrains.kotlinx:kotlinx-coroutines-slf4j`

## kotlinx.serialization

<https://github.com/Kotlin/kotlinx.serialization>. The Apache License 2.0.

- `org.jetbrains.kotlinx:kotlinx-serialization-core-jvm`
- `org.jetbrains.kotlinx:kotlinx-serialization-json-jvm`
- `org.jetbrains.kotlinx:kotlinx-serialization-json-io-jvm`

## kotlinx-io

<https://github.com/Kotlin/kotlinx-io>. The Apache License 2.0.

- `org.jetbrains.kotlinx:kotlinx-io-core-jvm`
- `org.jetbrains.kotlinx:kotlinx-io-bytestring-jvm`

## kotlinx.collections.immutable

<https://github.com/Kotlin/kotlinx.collections.immutable>. The Apache License 2.0.

- `org.jetbrains.kotlinx:kotlinx-collections-immutable-jvm`

## kotlinx-datetime

<https://github.com/Kotlin/kotlinx-datetime>. The Apache License 2.0.

- `org.jetbrains.kotlinx:kotlinx-datetime-jvm`

## Ktor

<https://ktor.io>. The Apache License 2.0.

- `io.ktor:ktor-client-core-jvm`
- `io.ktor:ktor-events-jvm`
- `io.ktor:ktor-http-cio-jvm`
- `io.ktor:ktor-http-jvm`
- `io.ktor:ktor-io-jvm`
- `io.ktor:ktor-network-jvm`
- `io.ktor:ktor-openapi-schema-jvm`
- `io.ktor:ktor-serialization-jvm`
- `io.ktor:ktor-serialization-kotlinx-json-jvm`
- `io.ktor:ktor-serialization-kotlinx-jvm`
- `io.ktor:ktor-server-auth-api-key-jvm`
- `io.ktor:ktor-server-auth-jvm`
- `io.ktor:ktor-server-content-negotiation-jvm`
- `io.ktor:ktor-server-core-jvm`
- `io.ktor:ktor-server-csrf-jvm`
- `io.ktor:ktor-server-routing-openapi-jvm`
- `io.ktor:ktor-server-sessions-jvm`
- `io.ktor:ktor-server-sse-jvm`
- `io.ktor:ktor-server-websockets-jvm`
- `io.ktor:ktor-sse-jvm`
- `io.ktor:ktor-utils-jvm`
- `io.ktor:ktor-websocket-serialization-jvm`
- `io.ktor:ktor-websockets-jvm`

## kaml

<https://github.com/charleskorn/kaml>. The Apache License 2.0.

- `com.charleskorn.kaml:kaml-jvm`

## SnakeYAML Engine KMP

<https://github.com/krzema12/snakeyaml-engine-kmp>. The Apache License 2.0.

- `it.krzeminski:snakeyaml-engine-kmp-jvm`

## Okio

<https://github.com/square/okio>. The Apache License 2.0.

- `com.squareup.okio:okio-jvm`

## UrlEncoder

<https://github.com/ethauvin/urlencoder>. The Apache License 2.0.

- `net.thauvin.erik.urlencoder:urlencoder-lib-jvm`

## Typesafe Config

<https://github.com/lightbend/config>. The Apache License 2.0.

- `com.typesafe:config`

## MCP Kotlin SDK

<https://github.com/modelcontextprotocol/kotlin-sdk>. The project is moving from the MIT License to the Apache
License 2.0: its new code is under the Apache License 2.0, and the contributions not yet relicensed stay under the MIT
License. The project's licence file, with both texts, as it stands for the version bundled:
`META-INF/licenses/io.modelcontextprotocol/kotlin-sdk/LICENSE`.

- `io.modelcontextprotocol:kotlin-sdk-core-jvm`
- `io.modelcontextprotocol:kotlin-sdk-server-jvm`

## kotlin-logging

<https://github.com/oshai/kotlin-logging>. The Apache License 2.0, with the project's copyright:
`META-INF/licenses/io.github.oshai/kotlin-logging-jvm/LICENSE`.

- `io.github.oshai:kotlin-logging-jvm`

## SLF4J

<https://www.slf4j.org>. The MIT License: `META-INF/licenses/org.slf4j/slf4j-api/LICENSE.txt`.

- `org.slf4j:slf4j-api`
- `org.slf4j:slf4j-nop`
