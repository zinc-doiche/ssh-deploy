package com.devport.deploy

import org.apache.sshd.client.SshClient
import org.apache.sshd.client.future.ConnectFuture
import org.apache.sshd.client.keyverifier.AcceptAllServerKeyVerifier
import org.apache.sshd.client.session.ClientSession
import org.apache.sshd.common.keyprovider.FileKeyPairProvider
import org.apache.sshd.sftp.client.SftpClient
import org.apache.sshd.sftp.client.SftpClientFactory
import org.gradle.api.logging.Logger
import java.util.concurrent.TimeUnit
import kotlin.io.path.Path


data class Identities(
    val username: String,
    val host: String,
    val port: Int,
    val privateKeyPath: String,
)


data class DeploySpec(
    val localJarPath: String,
    val remoteJarPath: String,
) {
    override fun toString(): String {
        return "DeploySpec(localJarPath='$localJarPath', remoteJarPath='$remoteJarPath')"
    }
}


fun ClientSession.useSftp(useSftp: (sftpClient: SftpClient) -> Unit) {
    SftpClientFactory.instance().createSftpClient(this).use(useSftp)
}

fun connectToSsh(identities: Identities, logger: Logger, useSession: (session: ClientSession) -> Unit) {
    buildClient(identities).run {
        start()

        runCatching {
            connect(identities)
                .verify(10, TimeUnit.SECONDS)
                .useSession { session ->
                    logger.lifecycle("✅ [SSH] Connecting to ${identities.host}:${identities.port}...")

                    session.auth().verify(10, TimeUnit.SECONDS)

                    logger.lifecycle("✅ [SSH] Authenticated as ${session.username}.")

                    useSession(session)
                }
        }.onFailure {
            logger.error("❌ [SSH] Connection Failed.", it)
            stop()
        }.onSuccess {
            logger.lifecycle("✅ [SSH] Connection End.")
            stop()
        }
    }
}

private fun buildClient(identities: Identities): SshClient {
    return SshClient.setUpDefaultClient().apply {
        serverKeyVerifier = AcceptAllServerKeyVerifier.INSTANCE
        keyIdentityProvider = FileKeyPairProvider(Path(identities.privateKeyPath))
    }
}

private fun SshClient.connect(identities: Identities): ConnectFuture {
    return connect(
        identities.username,
        identities.host,
        identities.port
    )
}

private fun ConnectFuture.useSession(useSession: (session: ClientSession) -> Unit) {
    session.use(useSession)
}
