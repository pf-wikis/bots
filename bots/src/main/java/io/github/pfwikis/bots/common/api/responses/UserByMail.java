package io.github.pfwikis.bots.common.api.responses;

import lombok.Data;
import lombok.EqualsAndHashCode;
import online.hegner.mwapigen.ttrpghistory.common.AnyJson;
import online.hegner.mwapigen.ttrpghistory.common.ApiResponse;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserByMail extends AnyJson implements ApiResponse {
	private boolean found;
	private long id;
	private String name;
}
