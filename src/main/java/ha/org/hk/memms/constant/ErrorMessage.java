package ha.org.hk.memms.constant;

public interface ErrorMessage {

    String INVALID_LOGIN = "Invalid user login, please check your username and password.";
    String INVALID_TOKEN = "Invalid token, please check your token.";
    String ITEM_CODE_NOT_FOUND = "Item code not found" ;
    String MBM_NOT_FOUND = "MBM not found";
    String DOCUMENT_NOT_FOUND = "Document not found.";
    String FILE_NOT_FOUND = "File not found.";
    String FILE_UPLOAD_FAILURE = "File upload failure.";
    String PERMISSION_DENIED = "Permission denied, please check your permission.";
    String VIRUS_FOUND = "Virus has detected on the file, please check the selected file before submission.";
    String SAME_RECORD = "duplicated file is found on the same Item MBM record, please check the selected file before submission.";
    String ROLE_NOT_FOUND = "User Role/Access Role not found";
}
