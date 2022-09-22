package com.jwi.groupwaremanager.service;

import com.jwi.groupwaremanager.entity.Banner;
import com.jwi.groupwaremanager.exception.CMissingDataException;
import com.jwi.groupwaremanager.model.banner.*;
import com.jwi.groupwaremanager.model.common.ListResult;
import com.jwi.groupwaremanager.repository.BannerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerService {
    private final BannerRepository bannerRepository;

    public void setBanner(BannerRequest request) {
        Banner banner = new Banner.BannerBuilder(request).build();
        bannerRepository.save(banner);
    }

    public ListResult<BannerHomeItem> getBannerHome() {
        List<Banner> banners = bannerRepository.findTop5ByOrderByIdDesc();
        List<BannerHomeItem> result = new LinkedList<>();
        banners.forEach(banner -> {
            BannerHomeItem bannerHomeItem = new BannerHomeItem.BannerItemBuilder(banner).build();
            result.add(bannerHomeItem);
        });

        return ListConvertService.settingResult(result);
    }

    public ListResult<BannerDetailItem> getBannerDetail() {
        List<Banner> banners = bannerRepository.findAll();
        List<BannerDetailItem> result = new LinkedList<>();
        banners.forEach(banner -> {
            BannerDetailItem bannerDetailItem = new BannerDetailItem.BannerDetailItemBuilder(banner).build();
            result.add(bannerDetailItem);
        });
        return ListConvertService.settingResult(result);
    }

    public void putBanner(long bannerId, PutBannerRequest request) {
        Banner banner = bannerRepository.findById(bannerId).orElseThrow(CMissingDataException::new);
        banner.putBanner(request);
        bannerRepository.save(banner);
    }

    public void putBannerDate(long bannerId, PutBannerDateRequest request) {
        Banner banner = bannerRepository.findById(bannerId).orElseThrow(CMissingDataException::new);
        banner.putBannerDate(request);
        bannerRepository.save(banner);
    }

    public void delBanner(long bannerId) {
        bannerRepository.deleteById(bannerId);
    }

}
