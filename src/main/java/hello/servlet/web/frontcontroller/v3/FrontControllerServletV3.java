package hello.servlet.web.frontcontroller.v3;

import hello.servlet.web.frontcontroller.ModelView;
import hello.servlet.web.frontcontroller.MyView;
import hello.servlet.web.frontcontroller.v3.controller.MemberFormControllerV3;
import hello.servlet.web.frontcontroller.v3.controller.MemberListControllerV3;
import hello.servlet.web.frontcontroller.v3.controller.MemberSaveControllerV3;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


@WebServlet(name = "frontControllerV3",urlPatterns = "/front-controller/v3/*")
public class FrontControllerServletV3 extends HttpServlet {

    //여기서 맵의 역할: key는 요청 URI를 의미하고, value는 실행할
    //controllerV3의 인스턴스를 의미한다.
    private Map<String,ControllerV3> controllerMap=new HashMap<>();

    //요청 URI로 해당하는 컨트롤러 객체를 찿는다.
    //미리 등록된 URI를 controller와 매핑하게 되는 것이다.
    public FrontControllerServletV3() {
        controllerMap.put("/front-controller/v3/members/new-form",new MemberFormControllerV3());
        controllerMap.put("/front-controller/v3/members/save",new MemberSaveControllerV3());
        controllerMap.put("/front-controller/v3/members",new MemberListControllerV3());
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String requestURI = request.getRequestURI();

        ControllerV3 controller = controllerMap.get(requestURI);
        if(controller == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        //paramMap

        //컨트롤러를 호출하고, ModelView를 반환한다.
        Map<String, String> paramMap = createParamMap(request);
        ModelView mv = controller.process(paramMap);

        String viewName = mv.getViewName();
        MyView view=viewResolver(viewName);

        //모델 데이터를 전달하는 것
        view.render(mv.getModel(), request, response);

    }

    //ViewResolver를 MyView로 변환한다. 실제 경로로 변환하는 것.
    private MyView viewResolver(String viewName) {
        return new MyView("/WEB-INF/views/"+ viewName +".jsp");
    }

    //요청 파라미터 -> paramMap으로 변환하는 일이다.
    //컨트롤러에 전달할 순수한 파라미터 Map을 생성해준다.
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
