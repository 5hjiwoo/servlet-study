package hello.servlet.web.frontcontroller.v5.adapter;

import hello.servlet.web.frontcontroller.ModelView;
import hello.servlet.web.frontcontroller.v4.ControllerV4;
import hello.servlet.web.frontcontroller.v5.MyHandlerAdapter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ControllerV4HandlerAdapter implements MyHandlerAdapter {

    @Override
    public boolean supports(Object handler) {
        return (handler instanceof ControllerV4);
    }

    @Override
    public ModelView handle(Object handler, HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ControllerV4 controller = (ControllerV4) handler;
        /**
         * HTTP 요청으로부터 파라미터를 꺼내서, paramMap에
         * Map<String,String> 형태로 담아준다. 아래의
         * createParamMap 메서드가 실제 구현을 담당하고 있다.
         */
        Map<String, String> paramMap = createParamMap(request);
        /**
         * 뷰에 넘길 데이터를 담을 model 객체를 생성
         * 이 모델은 키-값 쌍으로 정보를 담고, 컨트롤러가 여기에 값을 채워 넣음.
         */
        HashMap<String,Object> model = new HashMap<>();
        /**
         * 실제 ControllerV4의 process 메서드를 호출해 논리뷰 이름 따옴. process는 파라미터 맵과 모델을 받아서
         * 뷰 이름만 반환하고 모델은 내부에서 값을 채워넣는다.
         */
        String viewName = controller.process(paramMap,model);

        /**
         * 뷰 이름을 기반으로 ModelView 객체를 생성
         * 이 객체는 컨트롤러가 반환한 논리 뷰 이름을 가지고 있음.
         */
        ModelView mv = new ModelView(viewName);
        //모델에 담긴 데이터를 ModelView에 연결하여 model(data 값)과 뷰 이름을 모두 가지게 됨.
        mv.setModel(model);

        return mv;
    }

    private Map<String, String> createParamMap(HttpServletRequest request) {
        Map<String, String> paramMap = new HashMap<>();
        request.getParameterNames()
                .asIterator()
                .forEachRemaining(paramName ->
                        paramMap.put(paramName, request.getParameter(paramName))
                );
        return paramMap;
    }
}
