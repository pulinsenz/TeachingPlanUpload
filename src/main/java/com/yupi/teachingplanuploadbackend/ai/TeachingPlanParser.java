package com.yupi.teachingplanuploadbackend.ai;

import java.io.File;

public interface TeachingPlanParser {

    ParseOutput parse(File file, String originalName) throws Exception;
}
