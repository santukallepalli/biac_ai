import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RoutesRevisedComponent } from './routes-revised.component';

describe('RoutesRevisedComponent', () => {
  let component: RoutesRevisedComponent;
  let fixture: ComponentFixture<RoutesRevisedComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RoutesRevisedComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RoutesRevisedComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
