package com.awscertmanager.vouchers.application;

import com.awscertmanager.vouchers.application.dto.VoucherRequest;
import com.awscertmanager.vouchers.application.dto.VoucherResponse;
import com.awscertmanager.vouchers.domain.Voucher;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VoucherMapper {

    Voucher toEntity(VoucherRequest request);

    VoucherResponse toResponse(Voucher voucher);
}
