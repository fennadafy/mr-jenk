import hudson.slaves.SlaveComputer
import jenkins.model.Jenkins
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.PosixFilePermissions

// JCasC defines the node. Share only its inbound secret with the agent container.
def agent = Jenkins.get().getComputer('backend') as SlaveComputer
def directory = Path.of('/var/jenkins-pairing')
def pending = Files.createTempFile(directory, 'backend-', '.tmp',
    PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString('rw-------')))
try {
    Files.writeString(pending, agent.getJnlpMac())
    Files.move(pending, directory.resolve('backend'), StandardCopyOption.ATOMIC_MOVE,
        StandardCopyOption.REPLACE_EXISTING)
} finally {
    Files.deleteIfExists(pending)
}
