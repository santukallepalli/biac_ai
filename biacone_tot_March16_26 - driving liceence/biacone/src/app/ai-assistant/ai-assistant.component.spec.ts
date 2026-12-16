import { async, ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { SimpleChange } from '@angular/core';
import { AiAssistantComponent } from './ai-assistant.component';
import { AiAccessResponse, AiAssistantService } from './ai-assistant.service';
import { AuthService } from '../auth.service';
import { environment } from '../../environments/environment';

describe('AiAssistantComponent & Session Scoping', () => {
  let component: AiAssistantComponent;
  let fixture: ComponentFixture<AiAssistantComponent>;
  let aiService: AiAssistantService;
  let authService: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(async(() => {
    sessionStorage.clear();
    sessionStorage.setItem(
      'user',
      JSON.stringify({ employeeId: 301, unitId: '2', roleId: 215, firstName: 'Unit2' })
    );
    sessionStorage.setItem('Loginstatus', '1');

    TestBed.configureTestingModule({
      declarations: [AiAssistantComponent],
      imports: [FormsModule, HttpClientTestingModule, RouterTestingModule]
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AiAssistantComponent);
    component = fixture.componentInstance;
    aiService = TestBed.get(AiAssistantService);
    authService = TestBed.get(AuthService);
    httpMock = TestBed.get(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
  });

  it('fails closed with zero prompts when accessInfo is null or denied', () => {
    component.accessInfo = null;
    component.ngOnInit();
    expect(component.quickStartPrompts).toEqual([]);
    expect(component.canRefreshQuickStartPrompts).toBe(false);
    expect(component.headerSubtitle).toBe('BIACONE Operational AI');
    expect(component.heroSubtitle).toContain('not enabled');
    expect(component.composerPlaceholder).toBe('Ask Cherry...');

    const denied: AiAccessResponse = {
      allowed: false,
      roleId: 215,
      roleName: 'BAI-2 Unit Security',
      unitId: 2,
      scope: null,
      modules: []
    };
    component.accessInfo = denied;
    component.ngOnChanges({
      accessInfo: new SimpleChange(null, denied, false)
    });
    expect(component.quickStartPrompts).toEqual([]);
    expect(component.canRefreshQuickStartPrompts).toBe(false);
  });

  it('renders BIACONE Operational AI subtitle with role and clean fallbacks', () => {
    component.accessInfo = {
      allowed: true,
      roleId: 174,
      roleName: 'Super Admin',
      unitId: 7,
      scope: 'all',
      modules: ['Admin', 'Visitor', 'Vehicle', 'Vendor', 'Pass']
    };
    expect(component.headerSubtitle).toBe('BIACONE Operational AI \u2022 Super Admin');

    component.accessInfo = {
      allowed: true,
      roleId: 174,
      roleName: null,
      unitId: null,
      scope: 'all',
      modules: ['Admin', 'Visitor', 'Vehicle', 'Vendor', 'Pass']
    };
    expect(component.headerSubtitle).toBe('BIACONE Operational AI \u2022 Super Admin');

    component.accessInfo = {
      allowed: true,
      roleId: 215,
      roleName: '   ',
      unitId: 2,
      scope: 'unit',
      modules: ['Visitor']
    };
    expect(component.headerSubtitle).toBe('BIACONE Operational AI');
  });

  it('filters prompts strictly to permitted Visitor module and unit scope for single-module users', () => {
    const visitorUnit2: AiAccessResponse = {
      allowed: true,
      roleId: 215,
      roleName: 'BAI-2 Unit Security',
      unitId: 2,
      scope: 'unit',
      modules: ['Visitor']
    };
    component.accessInfo = visitorUnit2;
    component.ngOnInit();

    expect(component.headerSubtitle).toBe('BIACONE Operational AI \u2022 BAI-2 Unit Security');
    expect(component.heroSubtitle).toBe('Instant insights for Unit 2 across Visitors.');
    expect(component.composerPlaceholder).toBe('Ask Cherry about visitors...');
    fixture.detectChanges();
    component.isOpen = true;
    fixture.detectChanges();
    const compiledEl: HTMLElement = fixture.nativeElement;
    const headerTitle = compiledEl.querySelector('.biac-ai-title');
    const subtitleEl = compiledEl.querySelector('.biac-ai-subtitle');
    const heroTitle = compiledEl.querySelector('.biac-ai-hero-title');
    expect(headerTitle && headerTitle.textContent).toContain('Cherry');
    expect(subtitleEl && subtitleEl.getAttribute('title')).toBe(
      'BIACONE Operational AI \u2022 BAI-2 Unit Security'
    );
    expect(heroTitle && heroTitle.textContent).toContain('Cherry');
    expect(component.heroSubtitle).not.toContain('Fleet');
    expect(component.heroSubtitle).not.toContain('Vendors');
    expect(component.heroSubtitle).not.toContain('Passes');
    expect(component.heroSubtitle).not.toContain('Bus Shifts');

    expect(component.quickStartPrompts.length).toBe(4);
    expect(component.canRefreshQuickStartPrompts).toBe(true);

    for (let i = 0; i < 3; i++) {
      for (const p of component.quickStartPrompts) {
        expect(p.module).toBe('Visitor');
        expect(p.scope).toBe('unit');
        expect(p.title + ' ' + p.description + ' ' + p.prompt).not.toMatch(
          /Unit[\s-]?1|Unit[\s-]?3|all units|across units|across BIACONE|Which units/i
        );
      }
      component.refreshQuickStartPrompts(true);
    }
  });

  it('excludes hardcoded Unit 1, Unit 3, and all-units prompts for unit-scoped Vehicle users', () => {
    const vehicleUnit2: AiAccessResponse = {
      allowed: true,
      roleId: 216,
      roleName: 'BAI-2 Vehicle Coordinator',
      unitId: 2,
      scope: 'unit',
      modules: ['Vehicle Management']
    };
    component.accessInfo = vehicleUnit2;
    component.ngOnInit();

    expect(component.heroSubtitle).toBe('Instant insights for Unit 2 across Fleet & Bus Shifts.');
    expect(component.canRefreshQuickStartPrompts).toBe(true);

    for (let i = 0; i < 4; i++) {
      for (const p of component.quickStartPrompts) {
        expect(p.module).toBe('Vehicle');
        expect(p.scope).toBe('unit');
        const combined = p.title + ' ' + p.description + ' ' + p.prompt;
        expect(combined).not.toMatch(
          /Unit[\s-]?1|Unit[\s-]?3|all units|across units|across BIACONE|Which units/i
        );
      }
      component.refreshQuickStartPrompts(true);
    }
  });

  it('clears in-memory messages and refreshes prompts when accessInfo switches users', () => {
    const unit1Visitor: AiAccessResponse = {
      allowed: true,
      roleId: 213,
      roleName: 'BAI-1 Unit Security',
      unitId: 1,
      scope: 'unit',
      modules: ['Visitor']
    };
    const unit2Pass: AiAccessResponse = {
      allowed: true,
      roleId: 225,
      roleName: 'BAI-2 Pass Officer',
      unitId: 2,
      scope: 'unit',
      modules: ['Pass']
    };

    component.accessInfo = unit1Visitor;
    component.ngOnInit();
    component.messages = [
      { id: 1, role: 'user', content: 'Previous unit 1 chat', timestamp: new Date() },
      { id: 2, role: 'assistant', content: 'Previous answer', timestamp: new Date() }
    ];

    component.accessInfo = unit2Pass;
    component.ngOnChanges({
      accessInfo: new SimpleChange(unit1Visitor, unit2Pass, false)
    });

    expect(component.messages.length).toBe(0);
    expect(component.heroSubtitle).toBe('Instant insights for Unit 2 across Gate Passes.');
    for (const p of component.quickStartPrompts) {
      expect(p.module).toBe('Pass');
    }
  });

  it('clears stale biac_ai_token on 401 and clears Loginstatus on AuthService.logout()', () => {
    aiService.setToken('stale.jwt.token');
    expect(aiService.getToken()).toBe('stale.jwt.token');

    let accessResult: AiAccessResponse | null = null;
    aiService.checkAccess(301).subscribe((res) => {
      accessResult = res;
    });

    const baseUrl = environment.aiApiUrl.endsWith('/')
      ? environment.aiApiUrl
      : environment.aiApiUrl + '/';
    const req = httpMock.expectOne(baseUrl + 'access?employeeId=301');
    req.flush({ detail: 'Token expired' }, { status: 401, statusText: 'Unauthorized' });

    expect(accessResult && accessResult.allowed).toBe(false);
    expect(accessResult && accessResult.reason).toBe('token_expired');
    expect(aiService.getToken()).toBeNull();

    aiService.setToken('another.jwt.token');
    authService.logout();
    expect(sessionStorage.getItem('user')).toBeNull();
    expect(sessionStorage.getItem('Loginstatus')).toBeNull();
    expect(sessionStorage.getItem('biac_ai_token')).toBeNull();
  });
});
