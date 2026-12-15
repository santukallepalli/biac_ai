import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VisitorapprovalbyunitComponent } from './visitorapprovalbyunit.component';

describe('VisitorapprovalbyunitComponent', () => {
  let component: VisitorapprovalbyunitComponent;
  let fixture: ComponentFixture<VisitorapprovalbyunitComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VisitorapprovalbyunitComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VisitorapprovalbyunitComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
