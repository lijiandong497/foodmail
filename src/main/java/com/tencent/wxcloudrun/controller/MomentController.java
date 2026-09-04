package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.model.Moment;
import com.tencent.wxcloudrun.service.MomentService;
import com.tencent.wxcloudrun.util.RequestUtil;
import com.tencent.wxcloudrun.util.UrlUtil;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/moments")
public class MomentController {
  private final MomentService momentService;

  public MomentController(MomentService momentService) {
    this.momentService = momentService;
  }

  @GetMapping
  public ApiResponse list(@RequestParam(required = false) Integer limit,
      @RequestParam(required = false) Integer offset,
      HttpServletRequest request) {
    String openid = RequestUtil.clientId(request);
    List<Moment> moments = momentService.list(openid, limit, offset).stream()
        .peek(m -> UrlUtil.attachImageUrl(request, m))
        .collect(Collectors.toList());
    return ApiResponse.ok(moments);
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ApiResponse create(@RequestParam(required = false, defaultValue = "") String caption,
      @RequestParam(required = false, defaultValue = "") String nickname,
      @RequestParam("image") MultipartFile image,
      HttpServletRequest request) throws Exception {
    Moment moment = momentService.create(RequestUtil.clientId(request), nickname, caption, image);
    UrlUtil.attachImageUrl(request, moment);
    return ApiResponse.ok(moment);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse createJson(@RequestBody Map<String, Object> body, HttpServletRequest request) throws Exception {
    String caption = body.get("caption") == null ? "" : String.valueOf(body.get("caption"));
    String nickname = body.get("nickname") == null ? "" : String.valueOf(body.get("nickname"));
    List<String> images = extractImages(body);
    Moment moment;
    if (!images.isEmpty()) {
      moment = momentService.createFromCloudImages(RequestUtil.clientId(request), nickname, caption, images);
    } else {
      String imageBase64 = body.get("imageBase64") == null ? "" : String.valueOf(body.get("imageBase64"));
      String imageExt = body.get("imageExt") == null ? ".jpg" : String.valueOf(body.get("imageExt"));
      moment = momentService.createFromBase64(RequestUtil.clientId(request), nickname, caption, imageBase64,
          imageExt);
    }
    UrlUtil.attachImageUrl(request, moment);
    return ApiResponse.ok(moment);
  }

  @PostMapping(value = "/upload-binary", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public ApiResponse createBinary(
      @RequestHeader(value = "X-Moment-Caption", required = false, defaultValue = "") String caption,
      @RequestHeader(value = "X-Moment-Nickname", required = false, defaultValue = "") String nickname,
      @RequestHeader(value = "X-Image-Ext", required = false, defaultValue = ".jpg") String imageExt,
      @RequestBody byte[] imageBytes,
      HttpServletRequest request) {
    Moment moment = momentService.createFromBytes(
        RequestUtil.clientId(request),
        decodeHeader(nickname),
        decodeHeader(caption),
        imageBytes,
        imageExt);
    UrlUtil.attachImageUrl(request, moment);
    return ApiResponse.ok(moment);
  }

  @DeleteMapping("/{id}")
  public ApiResponse delete(@PathVariable String id, HttpServletRequest request) {
    momentService.delete(RequestUtil.clientId(request), id);
    return ApiResponse.ok(true);
  }

  @SuppressWarnings("unchecked")
  private List<String> extractImages(Map<String, Object> body) {
    List<String> images = new ArrayList<>();
    Object imagesObj = body.get("images");
    if (imagesObj instanceof List) {
      for (Object item : (List<Object>) imagesObj) {
        if (item != null) {
          String value = String.valueOf(item).trim();
          if (!value.isEmpty() && !"null".equals(value)) {
            images.add(value);
          }
        }
      }
    }
    if (images.isEmpty()) {
      String image = body.get("image") == null ? "" : String.valueOf(body.get("image")).trim();
      if (image.startsWith("cloud://") || image.startsWith("img-")) {
        images.add(image);
      }
    }
    return images;
  }

  private String decodeHeader(String value) {
    if (value == null) {
      return null;
    }
    try {
      return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
    } catch (Exception ex) {
      return value;
    }
  }
}
