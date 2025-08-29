package ha.org.hk.memms.pojo.vo.request;

import ha.org.hk.memms.pojo.vo.response.FileData;
import io.micrometer.core.lang.Nullable;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class AdditionalInformation {
        @Nullable
        private int acknowledgement;
        @Nullable
        private int vendorConfirmChecked;
        private String replacementRequirement;
        private List<PartsReplacementInfo> partsReplacementInfo;
        private List<FileData> fileData;
        private String fileRemarks;
}
