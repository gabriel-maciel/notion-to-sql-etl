package com.gm.notionsqletl.integration.notion;

import java.util.List;

import com.gm.notionsqletl.integration.notion.dto.NotionPageDto;

public interface NotionClient {

    List<NotionPageDto> fetchPages();
}
