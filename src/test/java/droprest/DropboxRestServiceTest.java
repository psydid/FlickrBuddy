package droprest;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.dropbox.core.DbxException;
import com.dropbox.core.v2.DbxClientV2;
import com.dropbox.core.v2.files.DbxUserFilesRequests;
import com.dropbox.core.v2.users.DbxUserUsersRequests;
import com.dropbox.core.v2.users.FullAccount;
import com.dropbox.core.v2.users.Name;
import org.junit.jupiter.api.Test;

class DropboxRestServiceTest {
    @Test
    void accountsWithTheSameEmailUseTheirOwnAuthenticatedFileClients() throws Exception {
        DropboxRestService first = new DropboxRestService();
        DropboxRestService second = new DropboxRestService();
        DbxUserFilesRequests firstFiles = mock(DbxUserFilesRequests.class);
        DbxUserFilesRequests secondFiles = mock(DbxUserFilesRequests.class);
        DbxClientV2 firstClient = client("dbid:first", firstFiles);
        DbxClientV2 secondClient = client("dbid:second", secondFiles);

        first.connect(firstClient);
        second.connect(secondClient);

        assertSame(firstFiles, first.getFiles());
        assertSame(secondFiles, second.getFiles());
        verify(firstClient.users().getCurrentAccount(), never()).getEmail();
        verify(secondClient.users().getCurrentAccount(), never()).getEmail();
    }

    @Test
    void accountLookupFailureDoesNotConnectTheClient() throws Exception {
        DropboxRestService service = new DropboxRestService();
        DbxClientV2 client = mock(DbxClientV2.class);
        DbxUserUsersRequests users = mock(DbxUserUsersRequests.class);
        when(client.users()).thenReturn(users);
        when(users.getCurrentAccount()).thenThrow(mock(DbxException.class));

        assertThrows(DbxException.class, () -> service.connect(client));
        verify(client, never()).files();
    }

    private DbxClientV2 client(String accountId, DbxUserFilesRequests files) throws Exception {
        DbxClientV2 client = mock(DbxClientV2.class);
        DbxUserUsersRequests users = mock(DbxUserUsersRequests.class);
        FullAccount account = mock(FullAccount.class);
        Name name = mock(Name.class);
        when(client.users()).thenReturn(users);
        when(client.files()).thenReturn(files);
        when(users.getCurrentAccount()).thenReturn(account);
        when(account.getAccountId()).thenReturn(accountId);
        lenient().when(account.getEmail()).thenReturn("shared@example.com");
        when(account.getName()).thenReturn(name);
        when(name.getDisplayName()).thenReturn("Dropbox user");
        return client;
    }
}
